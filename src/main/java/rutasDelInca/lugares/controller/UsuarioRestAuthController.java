package rutasDelInca.lugares.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.security.JwtUtil;
import rutasDelInca.lugares.service.PasswordlessService;
import rutasDelInca.lugares.service.UsuarioService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "${FRONTEND_URL:http://localhost:4200}")
public class UsuarioRestAuthController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioRestAuthController.class);

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordlessService passwordlessService;

    @Autowired
    public UsuarioRestAuthController(UsuarioService usuarioService,
                                     AuthenticationManager authenticationManager,
                                     JwtUtil jwtUtil,
                                     PasswordlessService passwordlessService) {
        this.usuarioService = usuarioService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.passwordlessService = passwordlessService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Map<String, String> request) {
        logger.info("Intento de registro para email: {}", request.get("email"));
        try {
            String email = request.get("email");
            String password = request.get("password");
            String nombre = request.get("nombre");

            if (email == null || password == null || nombre == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email, contraseña y nombre son requeridos"));
            }

            if (usuarioService.existeEmail(email)) {
                return ResponseEntity.badRequest().body(Map.of("error", "El email ya está registrado"));
            }

            passwordlessService.guardarUsuarioTemporal(email, password, nombre);
            passwordlessService.generarYEnviarCodigoVerificacion(email);

            logger.info("Código de verificación enviado a: {}", email);
            return ResponseEntity.ok(Map.of("mensaje", "Código de verificación enviado"));

        } catch (Exception e) {
            logger.error("Error en registro: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error en el servidor: " + e.getMessage()));
        }
    }

    @PostMapping("/verificar-email")
    public ResponseEntity<?> verificarEmail(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String codigo = request.get("codigo");

            if (email == null || codigo == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email y código son requeridos"));
            }

            Usuario usuario = passwordlessService.verificarCodigoYGuardarUsuario(email, codigo);

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    usuario.getUsername(),
                    null,
                    usuario.getAuthorities()
            );

            String token = jwtUtil.generarTokenDesdeUsuario(usuario);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            Map<String, Object> response = new HashMap<>();
            response.put("idUsuario", usuario.getIdUsuario());
            response.put("token", token);
            response.put("email", usuario.getUsername());
            response.put("nombre", usuario.getNombre());
            response.put("roles", usuario.getAuthorities());
            response.put("mensaje", "¡Email verificado correctamente!");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error en el servidor: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");

            if (email == null || password == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email y contraseña son requeridos"));
            }

            Usuario usuario = usuarioService.buscarPorEmail(email);

            if (!usuario.getEmailVerificado()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Debes verificar tu email antes de iniciar sesión"));
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtil.generateJwtToken(authentication);

            Map<String, Object> response = new HashMap<>();
            response.put("idUsuario", usuario.getIdUsuario());
            response.put("token", token);
            response.put("email", usuario.getUsername());
            response.put("nombre", usuario.getNombre());
            response.put("roles", usuario.getAuthorities());
            response.put("mensaje", "¡Bienvenido!");

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error en el servidor: " + e.getMessage()));
        }
    }

    @PostMapping("/reenviar-codigo")
    public ResponseEntity<?> reenviarCodigo(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");

            if (email == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email es requerido"));
            }

            passwordlessService.generarYEnviarCodigoVerificacion(email);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Código de verificación reenviado",
                    "email", email
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al reenviar código: " + e.getMessage()));
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                String email = auth.getName();
                Usuario usuario = usuarioService.buscarPorEmail(email);

                Map<String, Object> response = new HashMap<>();
                response.put("authenticated", true);
                response.put("idUsuario", usuario.getIdUsuario());
                response.put("email", usuario.getUsername());
                response.put("nombre", usuario.getNombre());
                response.put("roles", usuario.getAuthorities());

                return ResponseEntity.ok(response);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("authenticated", false, "error", "Token inválido"));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("authenticated", false));
    }
}
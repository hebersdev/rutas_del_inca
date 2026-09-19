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
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.security.JwtUtil;
import rutasDelInca.lugares.service.UsuarioService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")
public class UsuarioRestAuthController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioRestAuthController.class);

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    public UsuarioRestAuthController(UsuarioService usuarioService,
                                     AuthenticationManager authenticationManager,
                                     JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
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

            Usuario usuario = new Usuario();
            usuario.setEmail(email);
            usuario.setPassword(password);
            usuario.setNombre(nombre);

            Usuario usuarioGuardado = usuarioService.registrarUsuario(usuario);
            String token = jwtUtil.generarTokenDesdeUsuario(usuarioGuardado);

            return ResponseEntity.ok(respuestaAuth(usuarioGuardado, token, "Registro exitoso"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error en registro: ", e);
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

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtil.generateJwtToken(authentication);

            return ResponseEntity.ok(respuestaAuth(usuario, token, "¡Bienvenido!"));

        } catch (UsernameNotFoundException | BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error en el servidor: " + e.getMessage()));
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

    private Map<String, Object> respuestaAuth(Usuario usuario, String token, String mensaje) {
        Map<String, Object> response = new HashMap<>();
        response.put("idUsuario", usuario.getIdUsuario());
        response.put("token", token);
        response.put("email", usuario.getUsername());
        response.put("nombre", usuario.getNombre());
        response.put("roles", usuario.getAuthorities());
        response.put("mensaje", mensaje);
        return response;
    }
}

package rutasDelInca.lugares.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.security.JwtUtil;
import rutasDelInca.lugares.service.RoleService;
import rutasDelInca.lugares.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class UsuarioRestAuthController {

    private final UsuarioService usuarioService;
    private final RoleService roleService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    public UsuarioRestAuthController(UsuarioService usuarioService,
                                    RoleService roleService,
                                    AuthenticationManager authenticationManager,
                                    JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.roleService = roleService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Usuario usuario) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (usuario.getUsername() == null || usuario.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El nombre de usuario es requerido"));
            }
            if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "La contraseña es requerida"));
            }
            if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El email es requerido"));
            }

            // Verificar si username ya existe
            if (usuarioService.existeUsername(usuario.getUsername())) {
                return ResponseEntity.badRequest().body(Map.of("error", "El nombre de usuario ya está en uso"));
            }

            // Verificar si email ya existe
            if (usuarioService.existeEmail(usuario.getEmail())) {
                return ResponseEntity.badRequest().body(Map.of("error", "El correo electrónico ya está registrado"));
            }

            // Asignar rol por defecto si no tiene roles
            if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
                roleService.listarRoles().stream()
                        .filter(r -> "ROLE_USUARIO".equals(r.getName().name()))
                        .findFirst()
                        .ifPresent(rol -> usuario.getRoles().add(rol));
            }

            // Guardar usuario
            Usuario usuarioGuardado = usuarioService.registrarUsuario(usuario);

            response.put("mensaje", "Usuario registrado exitosamente");
            response.put("idUsuario", usuario.getIdUsuario());
            response.put("username", usuarioGuardado.getUsername());
            response.put("email", usuarioGuardado.getEmail());
            response.put("status", "OK");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al registrar usuario: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");

            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El username es requerido"));
            }
            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "La contraseña es requerida"));
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username.trim(), password.trim())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtil.generateJwtToken(authentication);
            Usuario usuario = usuarioService.buscarPorUsername(username);

            Map<String, Object> response = new HashMap<>();
            response.put("idUsuario", usuario.getIdUsuario());
            response.put("token", token);
            response.put("username", username);
            response.put("email", usuario.getEmail());
            response.put("nombre", usuario.getNombre());
            response.put("roles", usuario.getAuthorities());
            response.put("type", "Bearer");
            response.put("mensaje", "Login exitoso");

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas: usuario o contraseña incorrectos"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error en el servidor: " + e.getMessage()));
        }
    }

    // ENDPOINT PARA VERIFICAR TOKEN
    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                String username = auth.getName();
                Usuario usuario = usuarioService.buscarPorUsername(username);

                Map<String, Object> response = new HashMap<>();
                response.put("authenticated", true);
                response.put("idUsuario", usuario.getIdUsuario());
                response.put("username", username);
                response.put("email", usuario.getEmail());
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
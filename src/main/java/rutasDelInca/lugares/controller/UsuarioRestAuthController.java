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
                return ResponseEntity.badRequest().body(Map.of("error", "El email es requerido"));
            }

            if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "La contraseña es requerida"));
            }

            if (usuarioService.existeEmail(usuario.getUsername())) {
                return ResponseEntity.badRequest().body(Map.of("error", "El correo electrónico ya está registrado"));
            }

            if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
                roleService.listarRoles().stream()
                        .filter(r -> "ROLE_USUARIO".equals(r.getName().name()))
                        .findFirst()
                        .ifPresent(rol -> usuario.getRoles().add(rol));
            }

            Usuario usuarioGuardado = usuarioService.registrarUsuario(usuario);

            response.put("mensaje", "Usuario registrado exitosamente");
            response.put("idUsuario", usuario.getIdUsuario());
            response.put("email", usuarioGuardado.getUsername());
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
            String email = loginRequest.get("email");
            String password = loginRequest.get("password");
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "El correo electrónico es requerido"));
            }

            if (password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "La contraseña es requerida"));
            }

            Usuario usuario = usuarioService.buscarPorEmail(email);
            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Correo no registrado"));
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usuario.getUsername(), password.trim()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtil.generateJwtToken(authentication);

            Map<String, Object> response = new HashMap<>();
            response.put("idUsuario", usuario.getIdUsuario());
            response.put("token", token);
            response.put("email", usuario.getUsername());
            response.put("nombre", usuario.getNombre());
            response.put("roles", usuario.getAuthorities());
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas: usuario o contraseña incorrectos"));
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
}
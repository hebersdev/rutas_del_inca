package rutasDelInca.lugares.controller;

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
@CrossOrigin(origins = "http://localhost:4200") // Angular dev
public class AuthController {

    private final UsuarioService usuarioService;
    private final RoleService roleService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthController(UsuarioService usuarioService,
                          RoleService roleService,
                          AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.roleService = roleService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    // 🔹 Registro de usuario
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Usuario usuario) {
        Map<String, Object> response = new HashMap<>();

        if (usuarioService.existeUsername(usuario)) {
            response.put("error", "El nombre de usuario ya está en uso.");
            return response;
        }

        if (usuarioService.existeEmail(usuario)) {
            response.put("error", "El correo electrónico ya está registrado.");
            return response;
        }

        try {
            if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
                roleService.listarRoles().stream()
                        .filter(r -> "ROLE_USUARIO".equals(r.getName().name()))
                        .findFirst()
                        .ifPresent(usuario.getRoles()::add);
            }

            usuarioService.guardarUsuario(usuario);
            response.put("mensaje", "Usuario registrado exitosamente");
            response.put("status", "OK");
        } catch (Exception e) {
            response.put("error", "Error al registrar usuario: " + e.getMessage());
        }

        return response;
    }

    // 🔹 Login con JWT
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtil.generateJwtToken(authentication);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("username", username);
        response.put("mensaje", "Login exitoso");
        return response;
    }
}

package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.service.RoleService;
import rutasDelInca.lugares.service.UsuarioService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/admin/usuarios")
@CrossOrigin(origins = "http://localhost:4200")
public class UsuarioRestAdminController {

    private final UsuarioService usuarioService;
    private final RoleService roleService;

    @Autowired
    public UsuarioRestAdminController(UsuarioService usuarioService, RoleService roleService) {
        this.usuarioService = usuarioService;
        this.roleService = roleService;
    }

    @GetMapping
    public ResponseEntity<?> listarUsuarios() {
        try {
            List<Usuario> usuarios = usuarioService.listarUsuarios();
            Map<String, Object> response = new HashMap<>();
            response.put("usuarios", usuarios);
            response.put("roles", roleService.listarRoles());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener usuarios: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuario(@PathVariable Long id) {
        try {
            Usuario usuario = usuarioService.obtenerUsuarioPorId(id)
                    .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario."));
            Map<String, Object> response = new HashMap<>();
            response.put("usuario", usuario);
            response.put("roles", roleService.listarRoles());
            return ResponseEntity.ok(response);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener usuario: " + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> crearUsuario(@Valid @RequestBody Usuario usuario) {
        Map<String, Object> errors = new HashMap<>();

        usuario.setIdUsuario(null);

        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            errors.put("roles", "Seleccione al menos un rol.");
        }

        if (usuarioService.existeUsername(usuario.getUsername())) {
            errors.put("username", "El nombre de usuario ya está ocupado.");
        }

        if (usuarioService.existeEmail(usuario.getEmail())) {
            errors.put("email", "El correo electrónico ya está registrado.");
        }

        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            if (usuario.getPassword() != null && usuario.getPassword().startsWith("$2a$")) {
                errors.put("password", "La contraseña no debe estar codificada.");
                return ResponseEntity.badRequest().body(errors);
            }

            // ✅ SOLUCIÓN: Reemplazar los roles recibidos por roles gestionados de la BD
            if (usuario.getRoles() != null && !usuario.getRoles().isEmpty()) {
                Set<UserRole> managedRoles = new HashSet<>();
                for (UserRole role : usuario.getRoles()) {
                    // Buscar el rol persistido en la BD por su nombre
                    UserRole managedRole = roleService.obtenerRolPorNombre(role.getName())
                            .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + role.getName()));
                    managedRoles.add(managedRole);
                }
                usuario.setRoles(managedRoles);
            }

            usuarioService.guardarUsuario(usuario);

            Usuario usuarioGuardado = usuarioService.buscarPorUsername(usuario.getUsername());

            return ResponseEntity.status(HttpStatus.CREATED).body(usuarioGuardado);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al registrar usuario: " + e.getMessage());
        }
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @Valid @RequestBody Usuario usuarioRequest) {
        try {
            Usuario usuarioExistente = usuarioService.obtenerUsuarioPorId(id)
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

            Map<String, Object> errors = new HashMap<>();

            if (!usuarioExistente.getUsername().equals(usuarioRequest.getUsername()) &&
                    usuarioService.existeUsername(usuarioRequest.getUsername())) {
                errors.put("username", "El nombre de usuario ya está ocupado.");
            }

            if (!usuarioExistente.getEmail().equals(usuarioRequest.getEmail()) &&
                    usuarioService.existeEmail(usuarioRequest.getEmail())) {
                errors.put("email", "El correo electrónico ya está registrado.");
            }

            if (!errors.isEmpty()) {
                return ResponseEntity.badRequest().body(errors);
            }

            usuarioExistente.setUsername(usuarioRequest.getUsername());
            usuarioExistente.setEmail(usuarioRequest.getEmail());
            usuarioExistente.setNombre(usuarioRequest.getNombre());

            if (usuarioRequest.getPassword() != null &&
                    !usuarioRequest.getPassword().trim().isEmpty() &&
                    !usuarioRequest.getPassword().startsWith("$2a$")) {
                usuarioExistente.setPassword(usuarioRequest.getPassword());
            }

            // ✅ SOLUCIÓN: Actualizar también los roles con entidades gestionadas
            if (usuarioRequest.getRoles() != null && !usuarioRequest.getRoles().isEmpty()) {
                Set<UserRole> managedRoles = new HashSet<>();
                for (UserRole role : usuarioRequest.getRoles()) {
                    UserRole managedRole = roleService.obtenerRolPorNombre(role.getName())
                            .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + role.getName()));
                    managedRoles.add(managedRole);
                }
                usuarioExistente.setRoles(managedRoles);
            }

            usuarioService.guardarUsuario(usuarioExistente);

            Usuario usuarioActualizado = usuarioService.obtenerUsuarioPorId(id)
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado después de actualizar"));

            return ResponseEntity.ok(usuarioActualizado);

        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar usuario: " + e.getMessage());
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            Usuario usuario = usuarioService.obtenerUsuarioPorId(id)
                    .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario."));
            usuarioService.eliminarUsuario(id);
            return ResponseEntity.ok().body("Usuario eliminado correctamente");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar usuario: " + e.getMessage());
        }
    }

    @GetMapping("/roles")
    public ResponseEntity<?> listarRoles() {
        try {
            return ResponseEntity.ok(roleService.listarRoles());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener roles: " + e.getMessage());
        }
    }
}
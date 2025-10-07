package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.service.RoleService;
import rutasDelInca.lugares.service.UsuarioService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/usuarios")
@CrossOrigin(origins = "http://localhost:4200") // URL de Angular
public class UsuarioAdminController {

    private final UsuarioService usuarioService;
    private final RoleService roleService;

    @Autowired
    public UsuarioAdminController(UsuarioService usuarioService, RoleService roleService) {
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

        // Para usuario nuevo, establecer ID como null para las validaciones
        usuario.setId_usuario(null);

        // Validaciones
        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            errors.put("roles", "Seleccione al menos un rol.");
        }

        if (usuarioService.existeUsername(usuario)) {
            errors.put("username", "El nombre de usuario ya está ocupado.");
        }

        if (usuarioService.existeEmail(usuario)) {
            errors.put("email", "El correo electrónico ya está registrado.");
        }

        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            // Asegurar que la contraseña no esté codificada antes de guardar
            // El servicio se encargará de codificarla
            if (usuario.getPassword() != null && usuario.getPassword().startsWith("$2a$")) {
                // Si ya está codificada, es un error para un usuario nuevo
                errors.put("password", "La contraseña no debe estar codificada.");
                return ResponseEntity.badRequest().body(errors);
            }

            // Guardar usuario - el método es void
            usuarioService.guardarUsuario(usuario);

            // Para obtener el usuario guardado con ID, necesitamos buscarlo por username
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
            // Verificar que el usuario existe y obtener el usuario actual
            Usuario usuarioExistente = usuarioService.obtenerUsuarioPorId(id)
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

            Map<String, Object> errors = new HashMap<>();

            // Validaciones para actualización (excluyendo el usuario actual)
            if (!usuarioExistente.getUsername().equals(usuarioRequest.getUsername())) {
                // Crear un usuario temporal para la validación
                Usuario usuarioTemp = new Usuario();
                usuarioTemp.setUsername(usuarioRequest.getUsername());
                usuarioTemp.setId_usuario(id); // Establecer el ID actual para la validación

                if (usuarioService.existeUsername(usuarioTemp)) {
                    errors.put("username", "El nombre de usuario ya está ocupado.");
                }
            }

            if (!usuarioExistente.getEmail().equals(usuarioRequest.getEmail())) {
                // Crear un usuario temporal para la validación
                Usuario usuarioTemp = new Usuario();
                usuarioTemp.setEmail(usuarioRequest.getEmail());
                usuarioTemp.setId_usuario(id); // Establecer el ID actual para la validación

                if (usuarioService.existeEmail(usuarioTemp)) {
                    errors.put("email", "El correo electrónico ya está registrado.");
                }
            }

            if (!errors.isEmpty()) {
                return ResponseEntity.badRequest().body(errors);
            }

            // Actualizar solo los campos permitidos
            usuarioExistente.setUsername(usuarioRequest.getUsername());
            usuarioExistente.setEmail(usuarioRequest.getEmail());
            usuarioExistente.setNombre(usuarioRequest.getNombre());

            // Solo actualizar password si se proporciona uno nuevo y no está vacío
            if (usuarioRequest.getPassword() != null &&
                    !usuarioRequest.getPassword().trim().isEmpty() &&
                    !usuarioRequest.getPassword().startsWith("$2a$")) { // No es un hash bcrypt
                usuarioExistente.setPassword(usuarioRequest.getPassword());
            }

            // Actualizar roles
            if (usuarioRequest.getRoles() != null && !usuarioRequest.getRoles().isEmpty()) {
                usuarioExistente.setRoles(usuarioRequest.getRoles());
            }

            // Guardar usuario - el método es void, no retorna nada
            usuarioService.guardarUsuario(usuarioExistente);

            // Obtener el usuario actualizado para retornarlo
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
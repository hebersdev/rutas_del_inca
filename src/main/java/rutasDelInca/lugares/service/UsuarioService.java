package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.dao.UsuarioDAO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UsuarioService {
    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;

    @Autowired
    public UsuarioService(UsuarioDAO usuarioDAO, PasswordEncoder passwordEncoder, RoleService roleService) {
        this.usuarioDAO = usuarioDAO;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
    }

    @Transactional
    public Usuario guardarUsuario(Usuario usuario) {
        try {
            if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
                String encodedPassword = passwordEncoder.encode(usuario.getPassword());
                usuario.setPassword(encodedPassword);
            }

            return usuarioDAO.save(usuario); 

        } catch (Exception e) {
            throw new RuntimeException("Error al guardar usuario: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioDAO.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        UserRole rolUsuario = roleService.obtenerRolPorNombre(RoleName.ROLE_USUARIO)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USUARIO no encontrado"));

        Set<UserRole> roles = new HashSet<>();
        roles.add(rolUsuario);
        usuario.setRoles(roles);

        return guardarUsuario(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.findAll();
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioDAO.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Correo electrónico no registrado"));
    }

    public boolean existeEmail(String email) {
        return usuarioDAO.existsByEmail(email);
    }

    public void eliminarUsuario(Long id) {
        usuarioDAO.deleteById(id);
    }

    public Optional<Usuario> obtenerUsuarioPorId(Long id) {
        return usuarioDAO.findById(id);
    }

    public boolean esAdmin(String email) {
        try {
            Usuario usuario = buscarPorEmail(email);
            return usuario.getRoles().stream()
                    .anyMatch(rol -> RoleName.ROLE_ADMIN.equals(rol.getName()));
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }

    public boolean tieneRol(String email, RoleName rol) {
        try {
            Usuario usuario = buscarPorEmail(email);
            return usuario.getRoles().stream()
                    .anyMatch(userRol -> rol.equals(userRol.getName()));
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }
}
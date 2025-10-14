package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.repository.UsuarioRegisterRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    private final UsuarioRegisterRepository usuarioRegisterRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UsuarioService(UsuarioRegisterRepository usuarioRegisterRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRegisterRepository = usuarioRegisterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario guardarUsuario(Usuario usuario) {
        try {
            if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
                String encodedPassword = passwordEncoder.encode(usuario.getPassword());
                usuario.setPassword(encodedPassword);
            }

            return usuarioRegisterRepository.save(usuario);

        } catch (Exception e) {
            throw new RuntimeException("Error al guardar usuario: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioRegisterRepository.existsByUsername(usuario.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }
        if (usuarioRegisterRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        return guardarUsuario(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRegisterRepository.findAll();
    }

    public boolean existeEmail(String email) {
        return usuarioRegisterRepository.existsByEmail(email);
    }

    public boolean existeUsername(String username) {
        return usuarioRegisterRepository.existsByUsername(username);
    }

    public void eliminarUsuario(Long id) {
        usuarioRegisterRepository.deleteById(id);
    }

    public Optional<Usuario> obtenerUsuarioPorId(Long id) {
        return usuarioRegisterRepository.findById(id);
    }

    public Usuario buscarPorUsername(String username) {
        return usuarioRegisterRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRegisterRepository.findByEmail(email);
    }

    public boolean esAdmin(String username) {
        try {
            Usuario usuario = buscarPorUsername(username);
            return usuario.getRoles().stream()
                    .anyMatch(rol -> RoleName.ROLE_ADMIN.equals(rol.getName()));
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }

    public boolean tieneRol(String username, RoleName rol) {
        try {
            Usuario usuario = buscarPorUsername(username);
            return usuario.getRoles().stream()
                    .anyMatch(userRol -> rol.equals(userRol.getName()));
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }
}
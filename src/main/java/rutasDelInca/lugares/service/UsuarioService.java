package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.Usuario;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario guardarUsuario(Usuario usuario) {
        try {
            if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
                String encodedPassword = passwordEncoder.encode(usuario.getPassword());
                usuario.setPassword(encodedPassword);
            }

            return usuarioRepository.save(usuario); 

        } catch (Exception e) {
            throw new RuntimeException("Error al guardar usuario: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) { 
            throw new RuntimeException("El email ya está registrado");
        }

        return guardarUsuario(usuario);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Correo electrónico no registrado"));
    }

    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Optional<Usuario> obtenerUsuarioPorId(Long id) {
        return usuarioRepository.findById(id);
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
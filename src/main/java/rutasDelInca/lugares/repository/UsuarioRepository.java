package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rutasDelInca.lugares.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}

package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r.name = :rol")
    List<Usuario> findUsuariosByRol(@Param("rol") RoleName rol);
    List<Usuario> findByEmailVerificadoTrue();
}

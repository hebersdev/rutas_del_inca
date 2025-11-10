package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rutasDelInca.lugares.model.Usuario;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<UserRole, Long> {

    Optional<UserRole> findByName(RoleName name);
    boolean existsByName(RoleName name);
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r.name = :rol")
    List<Usuario> findUsuariosByRol(@Param("rol") RoleName rol);
}
package rutasDelInca.lugares.repository;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<UserRole, Long> {
    Optional<UserRole> findByName(RoleName name);
}
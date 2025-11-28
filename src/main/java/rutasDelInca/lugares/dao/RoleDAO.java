package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleDAO extends JpaRepository<UserRole, Long> {
    Optional<UserRole> findByName(RoleName name);
    boolean existsByName(RoleName name);
}
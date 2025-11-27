package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import java.util.List;
import java.util.Optional;

public interface RoleDAO {
    Optional<UserRole> findByName(RoleName name);
    Optional<UserRole> findById(Long id);
    UserRole save(UserRole role);
    List<UserRole> findAll();
}

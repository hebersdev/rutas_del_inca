package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import java.util.List;
import java.util.Optional;

public interface RoleDAO {
    Optional<UserRole> findByName(RoleName name);
    boolean existsByName(RoleName name);
    List<UserRole> findAll();
    UserRole save(UserRole role);
    void deleteById(Long id);
}
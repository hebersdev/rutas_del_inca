package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;

import java.util.List;
import java.util.Optional;

public interface RoleDAO {
    Optional<UserRole> findByName(RoleName name);
    List<UserRole> findAll();
    UserRole save(UserRole role);
    Optional<UserRole> findById(Long id);
}
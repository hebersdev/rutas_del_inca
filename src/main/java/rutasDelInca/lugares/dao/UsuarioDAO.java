package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.Usuario;

import java.util.List;
import java.util.Optional;


public interface UsuarioDAO {
    
    Optional<Usuario> findById(Long id);
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findAll();
    Usuario save(Usuario usuario);
    void deleteById(Long id);
    boolean existsByEmail(String email);
    void saveRolesForUser(Long userId, List<Long> roleIds);
    void deleteRolesForUser(Long userId);
}

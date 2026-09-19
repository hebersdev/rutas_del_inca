package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.Resena;
import java.util.List;
import java.util.Optional;

public interface ResenaDAO {
    Optional<Resena> findById(Long id);
    List<Resena> findAll();
    List<Resena> findByLugarId(Long lugarId);
    Resena save(Resena resena);
    void deleteById(Long id);
}

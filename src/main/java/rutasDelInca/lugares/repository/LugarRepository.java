package rutasDelInca.lugares.repository;

import rutasDelInca.lugares.model.Lugar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
public interface LugarRepository extends JpaRepository<Lugar, Long> {
    // Método para buscar atributo único
    boolean existsByNombre(String nombre);

    Optional<Lugar> findByNombre(String nombre);
}



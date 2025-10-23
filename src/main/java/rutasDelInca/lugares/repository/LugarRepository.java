package rutasDelInca.lugares.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.Lugar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface LugarRepository extends JpaRepository<Lugar, Long> {
    boolean existsByNombre(String nombre);
    Optional<Lugar> findByNombre(String nombre);
    @Query("SELECT l FROM Lugar l JOIN l.categoriaLugar c WHERE c = :categoria")
    List<Lugar> findByCategoria(@Param("categoria") CategoriaLugar categoria);
}


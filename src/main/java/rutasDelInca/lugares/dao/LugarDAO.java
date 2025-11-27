package rutasDelInca.lugares.dao;

import rutasDelInca.lugares.model.Lugar;

import java.util.List;
import java.util.Optional;

/**
 * Interface para acceso a datos de Lugar
 */
public interface LugarDAO {
    
    Optional<Lugar> findById(Long id);
    List<Lugar> findAll();
    Lugar save(Lugar lugar);
    void deleteById(Long id);
    
    // Métodos para manejar colecciones
    void saveCategorias(Long lugarId, List<String> categorias);
    void saveActividades(Long lugarId, List<String> actividades);
    void saveIdiomas(Long lugarId, List<String> idiomas);
    void saveActividadesProgramadas(Long lugarId, List<String> actividades);
    void savePermitido(Long lugarId, List<String> items);
    void saveNoPermitido(Long lugarId, List<String> items);
    void saveNoAptoPara(Long lugarId, List<String> items);
    void saveIncluye(Long lugarId, List<String> items);
}

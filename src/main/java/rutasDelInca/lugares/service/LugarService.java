package rutasDelInca.lugares.service;

import java.util.*;

import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.Lugar;

public interface LugarService {
    Lugar guardarLugar(Lugar lugar);
    List<Lugar> listarLugares();
    void eliminarLugar(Long id);
    Optional<Lugar> obtenerLugarPorId(Long id);
    boolean existsByNombre(String nombre);
    Lugar actualizarLugar(Long id, Lugar lugar);
    List<Lugar> listarPorCategoria(CategoriaLugar categoria);

}

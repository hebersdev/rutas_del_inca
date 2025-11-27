package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.dao.LugarDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LugarServiceImpl implements LugarService {

    private final LugarDAO lugarDAO;

    @Autowired
    public LugarServiceImpl(LugarDAO lugarDAO) {
        this.lugarDAO = lugarDAO;
    }

    @Override
    public Lugar guardarLugar(Lugar lugar) {
        // Note: findByNombre and existsByNombre not implemented in LugarDAO yet
        // You may need to add these methods if required
        return lugarDAO.save(lugar);
    }

    @Override
    public List<Lugar> listarLugares() {
        return lugarDAO.findAll();
    }

    @Override
    public List<Lugar> listarPorCategoria(CategoriaLugar categoria) {
        // Note: findByCategoria not implemented in LugarDAO yet
        // You may need to add this method or filter in Java
        return lugarDAO.findAll().stream()
                .filter(l -> l.getCategoriaLugar().contains(categoria))
                .toList();
    }

    @Override
    public void eliminarLugar(Long id) {
        lugarDAO.deleteById(id);
    }

    @Override
    public Optional<Lugar> obtenerLugarPorId(Long id) {
        return lugarDAO.findById(id);
    }
    
    @Override
    public Lugar actualizarLugar(Long id, Lugar lugar) {
        Lugar existente = lugarDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado con id: " + id));

        lugar.setId_lugar(id);
        return lugarDAO.save(lugar);
    }

    @Override
    public boolean existsByNombre(String nombre) {
        // Note: existsByNombre not implemented in LugarDAO yet
        // Temporary implementation using findAll
        return lugarDAO.findAll().stream()
                .anyMatch(l -> l.getNombre().equalsIgnoreCase(nombre));
    }
}

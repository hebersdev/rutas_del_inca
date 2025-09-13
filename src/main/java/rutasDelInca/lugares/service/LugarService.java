package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.repository.LugarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class LugarService {
    private final LugarRepository lugarRepository;

    @Autowired
    public LugarService(LugarRepository lugarRepository) {
        this.lugarRepository = lugarRepository;
    }

    public void guardarLugar(Lugar lugar) {
        Optional<Lugar> existente = lugarRepository.findByNombre(lugar.getNombre());

        if (existente.isPresent()) {
            // Si estamos creando una nuevo destino o editando a otra diferente con ese nombre
            if (lugar.getId_lugar() == null || !existente.get().getId_lugar().equals(lugar.getId_lugar())) {
                throw new IllegalArgumentException("Ya existe un lugar con ese nombre.");
            }
        }

        lugarRepository.save(lugar);
    }


    public List<Lugar> listarLugares() {
        return lugarRepository.findAll();
    }

    public void eliminarLugar(Long id) {
        lugarRepository.deleteById(id);
    }

    public Optional<Lugar> obtenerLugarPorId(Long id) {
        return lugarRepository.findById(id);
    }

    // --- Nuevos método para verificación de unicidad

    public boolean existsByNombre(String nombre) {
        return lugarRepository.existsByNombre(nombre);
    }
}
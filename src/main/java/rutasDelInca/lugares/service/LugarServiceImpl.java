package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.repository.LugarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LugarServiceImpl implements LugarService {

    private final LugarRepository lugarRepository;

    @Autowired
    public LugarServiceImpl(LugarRepository lugarRepository) {
        this.lugarRepository = lugarRepository;
    }

    @Override
    public Lugar guardarLugar(Lugar lugar) {
        Optional<Lugar> existente = lugarRepository.findByNombre(lugar.getNombre());
        if (existente.isPresent()) {
            if (lugar.getId_lugar() == null ||
                    !existente.get().getId_lugar().equals(lugar.getId_lugar())) {
                throw new IllegalArgumentException("Ya existe un lugar con ese nombre.");
            }
        }

        return lugarRepository.save(lugar);
    }

    @Override
    public List<Lugar> listarLugares() {
        return lugarRepository.findAll();
    }

    @Override
    public List<Lugar> listarPorCategoria(CategoriaLugar categoria) {
        return lugarRepository.findByCategoria(categoria);
    }


    @Override
    public void eliminarLugar(Long id) {
        lugarRepository.deleteById(id);
    }

    @Override
    public Optional<Lugar> obtenerLugarPorId(Long id) {
        return lugarRepository.findById(id);
    }
    @Override
    public Lugar actualizarLugar(Long id, Lugar lugar) {
        Lugar existente = lugarRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado con id: " + id));

        if (lugarRepository.existsByNombre(lugar.getNombre()) &&
                !existente.getNombre().equals(lugar.getNombre())) {
            throw new IllegalArgumentException("Ya existe un lugar con ese nombre.");
        }

        lugar.setId_lugar(id);
        return lugarRepository.save(lugar);
    }

    @Override
    public boolean existsByNombre(String nombre) {
        return lugarRepository.existsByNombre(nombre);
    }
}

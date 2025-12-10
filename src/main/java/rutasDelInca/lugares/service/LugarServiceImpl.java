package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.dao.LugarDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LugarServiceImpl implements LugarService {

    private final LugarDAO lugarDAO;

    @Autowired
    public LugarServiceImpl(LugarDAO lugarDAO) {
        this.lugarDAO = lugarDAO;
    }

    @Override
    public Lugar guardarLugar(Lugar lugar) {
        String slug = generateSlug(lugar.getNombre());
        
        if (lugarDAO.findBySlug(slug).isPresent()) {
           throw new RuntimeException("El nombre del lugar genera un link (slug) que ya existe. Por favor elige otro nombre.");
        }
        
        lugar.setSlug(slug);
        return lugarDAO.save(lugar);
    }

    @Override
    public List<Lugar> listarLugares() {
        return lugarDAO.findAll();
    }

    @Override
    public List<Lugar> listarPorCategoria(CategoriaLugar categoria) {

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

        if (!existente.getNombre().equalsIgnoreCase(lugar.getNombre())) {
            String newSlug = generateSlug(lugar.getNombre());
            Optional<Lugar> slugConflict = lugarDAO.findBySlug(newSlug);
            
            if (slugConflict.isPresent() && !slugConflict.get().getId_lugar().equals(id)) {
                throw new RuntimeException("El nuevo nombre genera un link (slug) que ya está en uso por otro lugar.");
            }
            lugar.setSlug(newSlug);
        } else {
            lugar.setSlug(existente.getSlug());
        }

        lugar.setId_lugar(id);
        return lugarDAO.save(lugar);
    }
    
    @Override
    public Optional<Lugar> obtenerLugarPorSlug(String slug) {
        return lugarDAO.findBySlug(slug);
    }

    @Override
    public boolean existsByNombre(String nombre) {
  
        return lugarDAO.findAll().stream()
                .anyMatch(l -> l.getNombre().equalsIgnoreCase(nombre));
    }

    private String generateSlug(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            return "";
        }
        
        return nombre
            .toLowerCase()
            .replaceAll("[áàäâ]", "a")
            .replaceAll("[éèëê]", "e")
            .replaceAll("[íìïî]", "i")
            .replaceAll("[óòöô]", "o")
            .replaceAll("[úùüû]", "u")
            .replaceAll("[ñ]", "n")
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "")
            .replaceAll("-+", "-");
    }
}

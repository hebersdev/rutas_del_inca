package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.exception.EntityNotFoundException;
import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.service.LugarService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lugares")
public class LugarRestController {

    private final LugarService lugarService;

    @Autowired
    public LugarRestController(LugarService lugarService) {
        this.lugarService = lugarService;
    }

    // 📌 Listar todos los lugares
    @GetMapping
    public List<Lugar> listarLugares() {
        return lugarService.listarLugares();
    }

    // 📌 Obtener un lugar por ID
    @GetMapping("/{id}")
    public Lugar obtenerLugar(@PathVariable Long id) {
        return lugarService.obtenerLugarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el lugar con ID: " + id, "/api/lugares"));
    }

    // 📌 Crear un nuevo lugar
    @PostMapping
    public Lugar crearLugar(@Valid @RequestBody Lugar lugar) {
        if (lugar.getId_lugar() == null && lugarService.existsByNombre(lugar.getNombre())) {
            throw new IllegalArgumentException("Ya existe un lugar con ese nombre.");
        }
        return lugarService.guardarLugar(lugar);
    }

    // 📌 Actualizar un lugar existente
    @PutMapping("/{id}")
    public Lugar actualizarLugar(@PathVariable Long id, @Valid @RequestBody Lugar lugar) {
        Lugar existente = lugarService.obtenerLugarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el lugar.", "/api/lugares"));

        if (!existente.getNombre().equals(lugar.getNombre()) && lugarService.existsByNombre(lugar.getNombre())) {
            throw new IllegalArgumentException("Ya existe otro lugar con ese nombre.");
        }

        lugar.setId_lugar(id); // aseguramos que actualice el correcto
        return lugarService.guardarLugar(lugar);
    }

    @DeleteMapping("/{id}")
    public void eliminarLugar(@PathVariable Long id) {
        lugarService.eliminarLugar(id);
    }
}

package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.model.CategoriaLugar;
import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.service.LugarService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")
@RestController
@RequestMapping("/api/lugares")
public class LugarRestController {

    private final LugarService lugarService;

    @Autowired
    public LugarRestController(LugarService lugarService) {
        this.lugarService = lugarService;
    }

    @GetMapping
    public List<Lugar> listarLugares() {
        return lugarService.listarLugares();
    }

    @GetMapping("/categoria/{categoria}")
    public List<Lugar> listarPorCategoria(@PathVariable String categoria) {
        try {
            CategoriaLugar categoriaEnum = CategoriaLugar.valueOf(categoria);
            return lugarService.listarPorCategoria(categoriaEnum);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Categoría no válida: " + categoria);
        }
    }



    @GetMapping("/{id}")
    public Optional<Lugar> obtenerLugar(@PathVariable Long id) {
        return lugarService.obtenerLugarPorId(id);
    }

    @GetMapping("/slug/{slug}")
    public Optional<Lugar> obtenerLugarPorSlug(@PathVariable String slug) {
        return lugarService.obtenerLugarPorSlug(slug);
    }

    @PostMapping
    public Lugar crearLugar(@Valid @RequestBody Lugar lugar) {
        return lugarService.guardarLugar(lugar);
    }

    @PutMapping("/{id}")
    public Lugar actualizarLugar(@PathVariable Long id, @Valid @RequestBody Lugar lugar) {
        return lugarService.actualizarLugar(id, lugar);
    }

    @DeleteMapping("/{id}")
    public void eliminarLugar(@PathVariable Long id) {
        lugarService.eliminarLugar(id);
    }
}


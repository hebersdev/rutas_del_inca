package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.exception.EntityNotFoundException;
import rutasDelInca.lugares.model.Lugar;
import rutasDelInca.lugares.service.LugarService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/lugar")
public class LugarController {

    private final LugarService lugarService;

    @Autowired
    public LugarController(LugarService lugarService) {
        this.lugarService = lugarService;
    }

    // Mostrar formulario para nuevo curso y listar los existentes
    @GetMapping("/nuevo")
    public String mostrarFormularioConLista(Model model) {
        model.addAttribute("lugar", new Lugar());
        model.addAttribute("lugares", lugarService.listarLugares());
        return "admin/lugar";
    }

    // Guardar o actualizar un curso
    @PostMapping("/guardar")
    public String guardarLugar(@Valid @ModelAttribute("lugar") Lugar lugar,
                               BindingResult result,
                               Model model, RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("lugares", lugarService.listarLugares());
            return "admin/lugar";
        }

        // Validación manual: nombre duplicado (solo si es nuevo)
        if (lugar.getId_lugar() == null && lugarService.existsByNombre(lugar.getNombre())) {
            model.addAttribute("cursos", lugarService.listarLugares());
            model.addAttribute("error", "Ya existe un lugar con ese nombre.");
            return "admin/lugar";
        }

        // Validación de nombre duplicado en edición
        if (lugar.getId_lugar() != null) {
            Lugar existente = lugarService.obtenerLugarPorId(lugar.getId_lugar())
                    .orElseThrow(() -> new EntityNotFoundException("No se encontró el lugar.", "/admin/lugar/nuevo"));
            if (existente != null && !existente.getNombre().equals(lugar.getNombre())
                    && lugarService.existsByNombre(lugar.getNombre())) {
                model.addAttribute("lugares", lugarService.listarLugares());
                model.addAttribute("error", "Ya existe otro lugar con ese nombre.");
                return "admin/lugar";
            }
        }

        // Guardar si todo está bien
        lugarService.guardarLugar(lugar);
        redirectAttributes.addFlashAttribute("exito", "El lugar se guardó correctamente.");
        return "redirect:/admin/lugar/nuevo";
    }

    // Método para sólo listar
    @GetMapping("/listar")
    public String listarLugares(Model model) {
        model.addAttribute("lugares", lugarService.listarLugares());
        return "admin/lugar";
    }

    // Eliminar curso por ID
    @GetMapping("/eliminar")
    public String eliminarLugar(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        lugarService.eliminarLugar(id);
        redirectAttributes.addFlashAttribute("exito", "El lugar se eliminó correctamente.");
        return "redirect:/admin/lugar/nuevo";
    }

    // Mostrar formulario para editar un curso existente
    @GetMapping("/editar")
    public String mostrarFormularioEditar(@RequestParam Long id, Model model) {
        Lugar lugar = lugarService.obtenerLugarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el lugar.", "/admin/lugar/nuevo"));
        model.addAttribute("lugar", lugar);
        model.addAttribute("lugares", lugarService.listarLugares());
        return "admin/lugar";
    }
}
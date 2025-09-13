package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.model.Lugar;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import rutasDelInca.lugares.service.LugarService;
import java.util.List;

@Controller
public class Controladores {

    @Autowired
    private LugarService lugarService;

    @GetMapping("/")
    public String inicio(){
        return "inicio";
    }

    @GetMapping("admin/lugar")
    public String curso(){
        return "curso";
    }

    @GetMapping("/lugares")
    public String mostrarLugares(Model model) {
        List<Lugar> activas = lugarService.listarLugares()
                .stream()
                .toList();

        model.addAttribute("lugares", activas);
        return "lugares";
    }
}

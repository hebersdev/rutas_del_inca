package rutasDelInca.lugares.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Resena;
import rutasDelInca.lugares.service.ResenaService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resenas")
@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")
public class ResenaController {

    private final ResenaService resenaService;

    public ResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    @PostMapping
    public ResponseEntity<?> crearResena(@RequestBody Map<String, Object> request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();

            Long idLugar = Long.valueOf(request.get("idLugar").toString());
            Integer calificacionGeneral = Integer.valueOf(request.get("calificacionGeneral").toString());
            Integer atencion = Integer.valueOf(request.get("atencion").toString());
            Integer experiencia = Integer.valueOf(request.get("experiencia").toString());
            Integer recomendacion = Integer.valueOf(request.get("recomendacion").toString());
            String comentario = (String) request.get("comentario");

            Resena resena = resenaService.crearResena(calificacionGeneral, atencion,
                    experiencia, recomendacion, comentario, email, idLugar);

            return ResponseEntity.status(HttpStatus.CREATED).body(resena);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno del servidor");
        }
    }

    @GetMapping("/lugar/{idLugar}")
    public ResponseEntity<List<Resena>> obtenerResenasPorLugar(@PathVariable Long idLugar) {
        List<Resena> resenas = resenaService.obtenerResenasPorLugar(idLugar);
        return ResponseEntity.ok(resenas);
    }

    @GetMapping("/mis-resenas")
    public ResponseEntity<List<Resena>> obtenerMisResenas() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        List<Resena> resenas = resenaService.obtenerResenasPorUsuario(email);
        return ResponseEntity.ok(resenas);
    }

    @GetMapping("/lugar/{idLugar}/resumen")
    public ResponseEntity<Map<String, Object>> obtenerResumenCalificaciones(@PathVariable Long idLugar) {
        Map<String, Object> resumen = resenaService.obtenerResumenCalificaciones(idLugar);
        return ResponseEntity.ok(resumen);
    }
}
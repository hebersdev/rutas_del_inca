package rutasDelInca.lugares.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Reserva;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.repository.UsuarioRepository;
import rutasDelInca.lugares.service.ReservaServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/reservas")
@CrossOrigin(origins = "http://localhost:4200")
public class ReservaController {

    private final ReservaServiceImpl reservaService;
    private final UsuarioRepository usuarioRepository;

    public ReservaController(ReservaServiceImpl reservaService, UsuarioRepository usuarioRepository) {
        this.reservaService = reservaService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody Reserva reserva) {
        try {
            // Obtener el usuario autenticado del contexto de seguridad
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();

            // Buscar el usuario por username
            Usuario usuario = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado: " + username));

            // Asignar el usuario completo a la reserva
            reserva.setUsuario(usuario);

            // Crear la reserva
            Reserva nuevaReserva = reservaService.crearReserva(reserva);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno del servidor");
        }
    }

    @GetMapping
    public ResponseEntity<List<Reserva>> listarReservas() {
        return ResponseEntity.ok(reservaService.listarReservas());
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<Reserva> pagarReserva(@PathVariable Long id) {
        Reserva pagada = reservaService.pagarReserva(id);
        return ResponseEntity.ok(pagada);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<Reserva> cancelarReserva(@PathVariable Long id) {
        Reserva cancelada = reservaService.cancelarReserva(id);
        return ResponseEntity.ok(cancelada);
    }

    @GetMapping("/usuario/{id_usuario}")
    public ResponseEntity<List<Reserva>> listarPorUsuario(@PathVariable Long id_usuario) {
        return ResponseEntity.ok(reservaService.listarPorUsuario(id_usuario));
    }
}
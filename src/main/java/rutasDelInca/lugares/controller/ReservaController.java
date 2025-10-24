package rutasDelInca.lugares.controller;

import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Reserva;
import rutasDelInca.lugares.service.ReservaService;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/disponibilidad")
    public List<String> disponibilidad(
            @RequestParam Long lugarId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @Min(0) int adultos,
            @RequestParam @Min(0) int ninos
    ) {
        return reservaService.horariosDisponibles(lugarId, fecha, adultos, ninos);
    }

    @PostMapping
    public Reserva crear(@RequestParam Long lugarId,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                         @RequestParam String horario,
                         @RequestParam @Min(0) int adultos,
                         @RequestParam @Min(0) int ninos) {
        return reservaService.crearReserva(lugarId, fecha, horario, adultos, ninos);
    }

    @PostMapping("/{id}/pagar")
    public Reserva pagar(@PathVariable Long id,
                         @RequestParam String metodoPago,
                         @RequestParam String codigoPago) {
        return reservaService.pagarReserva(id, metodoPago, codigoPago);
    }

    @GetMapping("/{id}")
    public Reserva obtener(@PathVariable Long id) {
        return reservaService.obtenerReserva(id);
    }
}

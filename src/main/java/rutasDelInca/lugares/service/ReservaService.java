package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.Reserva;

import java.time.LocalDate;
import java.util.List;

public interface ReservaService {
    List<String> horariosDisponibles(Long lugarId, LocalDate fecha, int adultos, int ninos);
    Reserva crearReserva(Long lugarId, LocalDate fecha, String horario, int adultos, int ninos);
    Reserva pagarReserva(Long reservaId, String metodoPago, String codigoPago);
    Reserva obtenerReserva(Long reservaId);
}

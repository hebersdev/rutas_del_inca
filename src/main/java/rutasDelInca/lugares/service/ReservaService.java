package rutasDelInca.lugares.service;

import rutasDelInca.lugares.model.Reserva;

import java.util.List;

public interface ReservaService {
    Reserva crearReserva(Reserva reserva);

    List<Reserva> listarReservas();

    Reserva pagarReserva(Long id);

    List<Reserva> listarPorUsuario(Long id_usuario);
}

package rutasDelInca.lugares.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rutasDelInca.lugares.model.*;
import rutasDelInca.lugares.repository.LugarRepository;
import rutasDelInca.lugares.repository.ReservaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final LugarRepository lugarRepository;
    private final ReservaRepository reservaRepository;

    public ReservaServiceImpl(LugarRepository lugarRepository, ReservaRepository reservaRepository) {
        this.lugarRepository = lugarRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    public List<String> horariosDisponibles(Long lugarId, LocalDate fecha, int adultos, int ninos) {
        Lugar lugar = lugarRepository.findById(lugarId)
                .orElseThrow(() -> new IllegalArgumentException("Lugar no encontrado"));

        int totalSolicitado = adultos + ninos;
        if (totalSolicitado <= 0) {
            return List.of();
        }

        List<String> disponibles = new ArrayList<>();
        for (String horario : lugar.getHorariosDisponibles()) {
            int reservadosAdultos = reservaRepository.totalAdultosReservados(lugarId, fecha, horario);
            int reservadosNinos = reservaRepository.totalNinosReservados(lugarId, fecha, horario);

            boolean hayStockAdultos = (lugar.getStockAdultosPorHorario() - reservadosAdultos) >= adultos;
            boolean hayStockNinos = (lugar.getStockNinosPorHorario() - reservadosNinos) >= ninos;
            boolean dentroDeLimite = totalSolicitado <= lugar.getMaxPorReserva();

            if (hayStockAdultos && hayStockNinos && dentroDeLimite) {
                disponibles.add(horario);
            }
        }
        return disponibles;
    }

    @Override
    @Transactional
    public Reserva crearReserva(Long lugarId, LocalDate fecha, String horario, int adultos, int ninos) {
        Lugar lugar = lugarRepository.findById(lugarId)
                .orElseThrow(() -> new IllegalArgumentException("Lugar no encontrado"));

        List<String> posibles = horariosDisponibles(lugarId, fecha, adultos, ninos);
        if (!posibles.contains(horario)) {
            throw new IllegalStateException("No hay disponibilidad en el horario seleccionado");
        }

        Reserva reserva = new Reserva();
        reserva.setLugar(lugar);
        reserva.setFecha(fecha);
        reserva.setHorario(horario);
        reserva.setAdultos(adultos);
        reserva.setNinos(ninos);

        double monto = (adultos + ninos) * (lugar.getPrecio());
        // descuento simple para niños (opcional): 50%
        monto -= (ninos * (lugar.getPrecio() * 0.5));
        reserva.setMontoTotal(Math.max(monto, 0));
        reserva.setEstado(ReservaEstado.CREADA);

        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional
    public Reserva pagarReserva(Long reservaId, String metodoPago, String codigoPago) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));
        if (reserva.getEstado() == ReservaEstado.PAGADA) {
            return reserva;
        }
        MetodoPago mp = MetodoPago.valueOf(metodoPago);
        reserva.setMetodoPago(mp);
        reserva.setCodigoPago(codigoPago);
        reserva.setEstado(ReservaEstado.PAGADA);
        return reservaRepository.save(reserva);
    }

    @Override
    public Reserva obtenerReserva(Long reservaId) {
        return reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));
    }
}

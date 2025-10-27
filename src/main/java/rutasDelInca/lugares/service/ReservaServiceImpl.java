package rutasDelInca.lugares.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.model.*;
import rutasDelInca.lugares.repository.ReservaRepository;
import rutasDelInca.lugares.repository.LugarRepository;
import rutasDelInca.lugares.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final LugarRepository lugarRepository;
    private final UsuarioRepository usuarioRepository; // ✅ Nuevo

    public ReservaServiceImpl(ReservaRepository reservaRepository,
                              LugarRepository lugarRepository,
                              UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.lugarRepository = lugarRepository;
        this.usuarioRepository = usuarioRepository; // ✅ Nuevo
    }

    @Override
    @Transactional
    public Reserva crearReserva(Reserva reserva) {
        try {
            System.out.println("Iniciando creación de reserva...");
            Lugar lugar = lugarRepository.findById(reserva.getLugar().getId_lugar())
                    .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

            // Validar fecha
            if (reserva.getFechaReserva() == null || reserva.getFechaReserva().isBefore(LocalDate.now())) {
                throw new RuntimeException("Fecha de reserva inválida");
            }

            // Validar usuario
            Usuario usuario = usuarioRepository.findById(reserva.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            reserva.setUsuario(usuario);

            // Validar stock si controlCupos está activo
            if (lugar.isControlCupos()) {
                if (reserva.getCantidadAdultos() > lugar.getStockAdulto() ||
                        reserva.getCantidadNinos() > lugar.getStockNino()) {
                    throw new RuntimeException("No hay suficiente stock disponible para este lugar.");
                }
            }

            // Calcular total
            double total = (reserva.getCantidadAdultos() + reserva.getCantidadNinos()) * lugar.getPrecio();
            reserva.setTotal(total);

            // Si el pago viene marcado como PAGADO, descontar stock
            if (reserva.getEstadoPago() == EstadoPago.PAGADO && lugar.isControlCupos()) {
                lugar.setStockAdulto(lugar.getStockAdulto() - reserva.getCantidadAdultos());
                lugar.setStockNino(lugar.getStockNino() - reserva.getCantidadNinos());
                lugarRepository.save(lugar);
                reserva.setFechaPago(java.time.LocalDateTime.now());
                String codigo = "ORD-" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                        + "-" + java.util.UUID.randomUUID().toString().substring(0, 8);
                reserva.setCodigoTransaccion(codigo);
            } else {
                reserva.setEstadoPago(EstadoPago.PENDIENTE);
            }

            Reserva guardada = reservaRepository.save(reserva);
            System.out.println("Reserva guardada con ID: " + guardada.getId_reserva());
            return guardada;

        } catch (Exception e) {
            System.err.println("Error al crear la reserva: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }


    @Transactional
    public Reserva pagarReserva(Long idReserva) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (reserva.getEstadoPago() == EstadoPago.PAGADO) {
            throw new RuntimeException("La reserva ya está pagada");
        }

        Lugar lugar = lugarRepository.findById(reserva.getLugar().getId_lugar())
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        if (lugar.isControlCupos()) {
            if (reserva.getCantidadAdultos() > lugar.getStockAdulto() ||
                    reserva.getCantidadNinos() > lugar.getStockNino()) {
                throw new RuntimeException("Stock insuficiente al intentar pagar");
            }

            lugar.setStockAdulto(lugar.getStockAdulto() - reserva.getCantidadAdultos());
            lugar.setStockNino(lugar.getStockNino() - reserva.getCantidadNinos());
            lugarRepository.save(lugar);
        }

        // Generar código de transacción
        String codigo = "ORD-" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + java.util.UUID.randomUUID().toString().substring(0, 8);

        reserva.setEstadoPago(EstadoPago.PAGADO);
        reserva.setFechaPago(java.time.LocalDateTime.now());
        reserva.setCodigoTransaccion(codigo);

        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva cancelarReserva(Long idReserva) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (reserva.getEstadoPago() == EstadoPago.CANCELADO) {
            throw new RuntimeException("La reserva ya está cancelada");
        }

        Lugar lugar = lugarRepository.findById(reserva.getLugar().getId_lugar())
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        if (reserva.getEstadoPago() == EstadoPago.PAGADO && lugar.isControlCupos()) {
            lugar.setStockAdulto(lugar.getStockAdulto() + reserva.getCantidadAdultos());
            lugar.setStockNino(lugar.getStockNino() + reserva.getCantidadNinos());
            lugarRepository.save(lugar);
        }

        reserva.setEstadoPago(EstadoPago.CANCELADO);
        return reservaRepository.save(reserva);
    }

    public List<Reserva> listarReservas() {
        return reservaRepository.findAll();
    }

    @Override
    public List<Reserva> listarPorUsuario(Long id_usuario) {
        return reservaRepository.findByUsuarioIdUsuario(id_usuario);
    }
}

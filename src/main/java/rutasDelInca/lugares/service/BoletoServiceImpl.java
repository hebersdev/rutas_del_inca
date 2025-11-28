package rutasDelInca.lugares.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.model.*;
import rutasDelInca.lugares.dao.BoletoDAO;
import rutasDelInca.lugares.dao.LugarDAO;
import rutasDelInca.lugares.dao.UsuarioDAO;
import java.time.LocalDate;
import java.util.List;

@Service
public class BoletoServiceImpl implements BoletoService {

    private final BoletoDAO boletoDAO;
    private final LugarDAO lugarDAO;
    private final UsuarioDAO usuarioDAO;

    public BoletoServiceImpl(BoletoDAO boletoDAO,
                             LugarDAO lugarDAO,
                             UsuarioDAO usuarioDAO) {
        this.boletoDAO = boletoDAO;
        this.lugarDAO = lugarDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    @Transactional
    public Boleto crearBoleto(Boleto boleto) {
        try {
            System.out.println("Iniciando creación de boleto...");

            Lugar lugar = lugarDAO.findById(boleto.getLugar().getId_lugar())
                    .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

            boleto.setLugar(lugar);

            if (boleto.getFechaBoleto() == null || boleto.getFechaBoleto().isBefore(LocalDate.now())) {
                throw new RuntimeException("Fecha de boleto inválida");
            }

            Usuario usuario = usuarioDAO.findById(boleto.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            boleto.setUsuario(usuario);

            if (lugar.isControlCupos()) {
                if (boleto.getCantidadAdultos() > lugar.getStockAdulto() ||
                        boleto.getCantidadNinos() > lugar.getStockNino()) {
                    throw new RuntimeException("No hay suficiente stock disponible para este lugar.");
                }
            }

            double total = (boleto.getCantidadAdultos() + boleto.getCantidadNinos()) * lugar.getPrecio();
            boleto.setTotal(total);

            if (boleto.getEstadoPago() == EstadoPago.PAGADO && lugar.isControlCupos()) {
                lugar.setStockAdulto(lugar.getStockAdulto() - boleto.getCantidadAdultos());
                lugar.setStockNino(lugar.getStockNino() - boleto.getCantidadNinos());
                lugarDAO.save(lugar);
                boleto.setFechaPago(java.time.LocalDateTime.now());
                String codigo = "ORD-"
                        + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                        + "-" + java.util.UUID.randomUUID().toString().substring(0, 8);
                boleto.setCodigoTransaccion(codigo);
            } else {
                boleto.setEstadoPago(EstadoPago.PENDIENTE);
            }

            Boleto guardada = boletoDAO.save(boleto);
            System.out.println("Boleto guardada con ID: " + guardada.getId_Boleto());
            return guardada;

        } catch (Exception e) {
            System.err.println("Error al crear la boleto: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Transactional
    public Boleto pagarBoleto(Long id_reserv) {
        Boleto boleto = boletoDAO.findById(id_reserv)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrada"));

        if (boleto.getEstadoPago() == EstadoPago.PAGADO) {
            throw new RuntimeException("La boleto ya está pagada");
        }

        Lugar lugar = lugarDAO.findById(boleto.getIdLugar())
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        boleto.setLugar(lugar);

        if (lugar.isControlCupos()) {
            if (boleto.getCantidadAdultos() > lugar.getStockAdulto() ||
                    boleto.getCantidadNinos() > lugar.getStockNino()) {
                throw new RuntimeException("Stock insuficiente al intentar pagar");
            }

            lugar.setStockAdulto(lugar.getStockAdulto() - boleto.getCantidadAdultos());
            lugar.setStockNino(lugar.getStockNino() - boleto.getCantidadNinos());
            lugarDAO.save(lugar);
        }

        String codigo = "ORD-" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + java.util.UUID.randomUUID().toString().substring(0, 8);

        boleto.setEstadoPago(EstadoPago.PAGADO);
        boleto.setFechaPago(java.time.LocalDateTime.now());
        boleto.setCodigoTransaccion(codigo);

        return boletoDAO.save(boleto);
    }

    @Transactional
    public Boleto cancelarBoleto(Long id_reserv) {
        Boleto boleto = boletoDAO.findById(id_reserv)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrada"));

        if (boleto.getEstadoPago() == EstadoPago.CANCELADO) {
            throw new RuntimeException("La boleto ya está cancelada");
        }

        Lugar lugar = lugarDAO.findById(boleto.getIdLugar())
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        boleto.setLugar(lugar);

        if (boleto.getEstadoPago() == EstadoPago.PAGADO && lugar.isControlCupos()) {
            lugar.setStockAdulto(lugar.getStockAdulto() + boleto.getCantidadAdultos());
            lugar.setStockNino(lugar.getStockNino() + boleto.getCantidadNinos());
            lugarDAO.save(lugar);
        }

        boleto.setEstadoPago(EstadoPago.CANCELADO);
        return boletoDAO.save(boleto);
    }

    @Override
    public Boleto validarBoleto(Long idBoleto) {
        Boleto boleto = boletoDAO.findById(idBoleto)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        if (boleto.getEstadoBoleto() != EstadoBoleto.DISPONIBLE) {
            throw new RuntimeException("El boleto no está disponible para validación");
        }

        if (!boleto.getFechaBoleto().equals(LocalDate.now())) {
            throw new RuntimeException("El boleto no corresponde a la fecha actual");
        }

        boleto.setEstadoBoleto(EstadoBoleto.USADO);
        boleto.setFechaUso(LocalDate.now());

        return boletoDAO.save(boleto);
    }

    public List<Boleto> listarBoletos() {
        return boletoDAO.findAll();
    }

    @Override
    public List<Boleto> listarPorUsuario(Long id_usuario) {
        return boletoDAO.findByUsuarioId(id_usuario);
    }

    @Override
    public void eliminarBoleto(Long id) {
        Boleto boleto = boletoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("El boleto no existe con id: " + id));
        boletoDAO.deleteById(id);
    }
}

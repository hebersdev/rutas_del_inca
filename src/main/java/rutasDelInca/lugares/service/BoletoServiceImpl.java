package rutasDelInca.lugares.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.model.*;
import rutasDelInca.lugares.dao.BoletoDAO;
import rutasDelInca.lugares.dao.LugarDAO;
import rutasDelInca.lugares.dao.UsuarioDAO;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
        if (boleto.getIdLugar() == null) {
            throw new RuntimeException("id_lugar es requerido");
        }
        if (boleto.getIdUsuario() == null) {
            throw new RuntimeException("id_usuario es requerido");
        }
        if (boleto.getFechaBoleto() == null) {
            boleto.setFechaBoleto(LocalDate.now());
        }

        Lugar lugar = lugarDAO.findById(boleto.getIdLugar())
                .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

        if (boleto.getNombreLugar() == null) {
            boleto.setNombreLugar(lugar.getNombre());
        }

        Usuario usuario = usuarioDAO.findById(boleto.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (lugar.isControlCupos()) {
            if (boleto.getCantidadAdultos() > lugar.getStockAdulto()) {
                throw new RuntimeException("No hay suficiente stock para adultos");
            }
            if (boleto.getCantidadNinos() > lugar.getStockNino()) {
                throw new RuntimeException("No hay suficiente stock para niños");
            }
        }

        double total = (boleto.getCantidadAdultos() * lugar.getPrecio()) +
                (boleto.getCantidadNinos() * lugar.getPrecio());
        boleto.setTotal(total);

        if (boleto.getEstadoPago() == null) {
            boleto.setEstadoPago(EstadoPago.PENDIENTE);
        }
        if (boleto.getEstadoBoleto() == null) {
            boleto.setEstadoBoleto(EstadoBoleto.DISPONIBLE);
        }

        if (boleto.getEstadoPago() == EstadoPago.PAGADO && lugar.isControlCupos()) {
            lugar.setStockAdulto(lugar.getStockAdulto() - boleto.getCantidadAdultos());
            lugar.setStockNino(lugar.getStockNino() - boleto.getCantidadNinos());
            lugarDAO.save(lugar);
            boleto.setFechaPago(LocalDateTime.now());
            String codigo = "ORD-" + LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-" +
                    java.util.UUID.randomUUID().toString().substring(0, 8);
            boleto.setCodigoTransaccion(codigo);
        }

        return boletoDAO.save(boleto);
    }

    @Override
    @Transactional
    public Boleto pagarBoleto(Long id_boleto) {
        Boleto boleto = boletoDAO.findById(id_boleto)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        if (boleto.getEstadoPago() == EstadoPago.PAGADO) {
            throw new RuntimeException("El boleto ya está pagado");
        }

        Lugar lugar = boleto.getLugar();
        if (lugar == null) {
            lugar = lugarDAO.findById(boleto.getIdLugar())
                    .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));
            boleto.setLugar(lugar);
        }

        if (lugar.isControlCupos()) {
            if (boleto.getCantidadAdultos() > lugar.getStockAdulto()) {
                throw new RuntimeException("Stock insuficiente para adultos al intentar pagar");
            }
            if (boleto.getCantidadNinos() > lugar.getStockNino()) {
                throw new RuntimeException("Stock insuficiente para niños al intentar pagar");
            }

            lugar.setStockAdulto(lugar.getStockAdulto() - boleto.getCantidadAdultos());
            lugar.setStockNino(lugar.getStockNino() - boleto.getCantidadNinos());
            lugarDAO.save(lugar);
        }

        String codigo = "ORD-" + LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-" +
                java.util.UUID.randomUUID().toString().substring(0, 8);

        boleto.setEstadoPago(EstadoPago.PAGADO);
        boleto.setFechaPago(LocalDateTime.now());
        boleto.setCodigoTransaccion(codigo);

        return boletoDAO.save(boleto);
    }

    @Override
    @Transactional
    public Boleto cancelarBoleto(Long id_boleto) {
        Boleto boleto = boletoDAO.findById(id_boleto)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        if (boleto.getEstadoPago() == EstadoPago.CANCELADO) {
            throw new RuntimeException("El boleto ya está cancelado");
        }

        Lugar lugar = boleto.getLugar();
        if (lugar == null) {
            lugar = lugarDAO.findById(boleto.getIdLugar())
                    .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));
            boleto.setLugar(lugar);
        }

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

    @Override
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
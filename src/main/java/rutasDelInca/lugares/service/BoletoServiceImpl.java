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
        try {
            System.out.println("Iniciando creación de boleto...");

            // CORRECCIÓN: Usar id_lugar directamente
            Lugar lugar = lugarDAO.findById(boleto.getIdLugar())
                    .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));

            boleto.setLugar(lugar);
            boleto.setNombreLugar(lugar.getNombre());

            if (boleto.getFechaBoleto() == null || boleto.getFechaBoleto().isBefore(LocalDate.now())) {
                throw new RuntimeException("Fecha de boleto inválida");
            }

            Usuario usuario = usuarioDAO.findById(boleto.getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            boleto.setUsuario(usuario);

            // VERIFICACIÓN DE STOCK MEJORADA
            if (lugar.isControlCupos()) {
                System.out.println("Stock disponible - Adultos: " + lugar.getStockAdulto() + ", Niños: " + lugar.getStockNino());
                System.out.println("Solicitado - Adultos: " + boleto.getCantidadAdultos() + ", Niños: " + boleto.getCantidadNinos());

                if (boleto.getCantidadAdultos() > lugar.getStockAdulto()) {
                    throw new RuntimeException("No hay suficiente stock para adultos. Disponible: " + lugar.getStockAdulto());
                }
                if (boleto.getCantidadNinos() > lugar.getStockNino()) {
                    throw new RuntimeException("No hay suficiente stock para niños. Disponible: " + lugar.getStockNino());
                }
            }

            double total = (boleto.getCantidadAdultos() * lugar.getPrecio()) +
                    (boleto.getCantidadNinos() * lugar.getPrecio());
            boleto.setTotal(total);

            if (boleto.getEstadoPago() == EstadoPago.PAGADO && lugar.isControlCupos()) {
                lugar.setStockAdulto(lugar.getStockAdulto() - boleto.getCantidadAdultos());
                lugar.setStockNino(lugar.getStockNino() - boleto.getCantidadNinos());
                lugarDAO.save(lugar);
                boleto.setFechaPago(LocalDateTime.now());
                String codigo = "ORD-" + LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-" +
                        java.util.UUID.randomUUID().toString().substring(0, 8);
                boleto.setCodigoTransaccion(codigo);
            } else {
                boleto.setEstadoPago(EstadoPago.PENDIENTE);
            }

            Boleto guardado = boletoDAO.save(boleto);
            System.out.println("Boleto guardado con ID: " + guardado.getId_Boleto());
            return guardado;

        } catch (Exception e) {
            System.err.println("Error al crear el boleto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al crear boleto: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Boleto pagarBoleto(Long id_boleto) {
        Boleto boleto = boletoDAO.findById(id_boleto)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        if (boleto.getEstadoPago() == EstadoPago.PAGADO) {
            throw new RuntimeException("El boleto ya está pagado");
        }

        // CORRECCIÓN: Cargar lugar desde la relación existente
        Lugar lugar = boleto.getLugar();
        if (lugar == null) {
            lugar = lugarDAO.findById(boleto.getIdLugar())
                    .orElseThrow(() -> new RuntimeException("Lugar no encontrado"));
            boleto.setLugar(lugar);
        }

        if (lugar.isControlCupos()) {
            System.out.println("Verificando stock para pago...");
            System.out.println("Stock disponible - Adultos: " + lugar.getStockAdulto() + ", Niños: " + lugar.getStockNino());

            if (boleto.getCantidadAdultos() > lugar.getStockAdulto()) {
                throw new RuntimeException("Stock insuficiente para adultos al intentar pagar. Disponible: " + lugar.getStockAdulto());
            }
            if (boleto.getCantidadNinos() > lugar.getStockNino()) {
                throw new RuntimeException("Stock insuficiente para niños al intentar pagar. Disponible: " + lugar.getStockNino());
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
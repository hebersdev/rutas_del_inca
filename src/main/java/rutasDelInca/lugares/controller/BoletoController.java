package rutasDelInca.lugares.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Boleto;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.dao.UsuarioDAO;
import rutasDelInca.lugares.service.BoletoServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/boletos")
@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")
public class BoletoController {

    private final BoletoServiceImpl BoletoService;
    private final UsuarioDAO usuarioDAO;

    public BoletoController(BoletoServiceImpl BoletoService, UsuarioDAO usuarioDAO) {
        this.BoletoService = BoletoService;
        this.usuarioDAO = usuarioDAO;
    }

    @GetMapping("/mis-boletos")
    public ResponseEntity<?> listarMisBoletos() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Usuario usuario = usuarioDAO.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado"));

        List<Boleto> boletos = BoletoService.listarPorUsuario(usuario.getIdUsuario());

        return ResponseEntity.ok(boletos);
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
        boleto.setNombreLugar(lugar.getNombre()); // Asegurar nombre del lugar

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

        Boleto guardada = boletoDAO.save(boleto);
        System.out.println("Boleto guardado con ID: " + guardada.getId_Boleto());
        return guardada;

    } catch (Exception e) {
        System.err.println("Error al crear el boleto: " + e.getMessage());
        e.printStackTrace();
        throw new RuntimeException("Error al crear boleto: " + e.getMessage());
    }
}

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

    @GetMapping
    public ResponseEntity<List<Boleto>> listarBoletos() {
        return ResponseEntity.ok(BoletoService.listarBoletos());
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<Boleto> pagarBoleto(@PathVariable Long id) {
        Boleto pagada = BoletoService.pagarBoleto(id);
        return ResponseEntity.ok(pagada);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<Boleto> cancelarBoleto(@PathVariable Long id) {
        Boleto cancelada = BoletoService.cancelarBoleto(id);
        return ResponseEntity.ok(cancelada);
    }

    @GetMapping("/usuario/{id_usuario}")
    public ResponseEntity<List<Boleto>> listarPorUsuario(@PathVariable Long id_usuario) {
        return ResponseEntity.ok(BoletoService.listarPorUsuario(id_usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarBoleto(@PathVariable Long id) {
        try {
            BoletoService.eliminarBoleto(id);
            return ResponseEntity.ok("Boleto eliminado correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
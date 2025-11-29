package rutasDelInca.lugares.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Boleto;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.dao.UsuarioDAO;
import rutasDelInca.lugares.service.BoletoService;

import java.util.List;

@RestController
@RequestMapping("/api/boletos")
@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")
public class BoletoController {

    private final BoletoService boletoService;
    private final UsuarioDAO usuarioDAO;

    public BoletoController(BoletoService boletoService, UsuarioDAO usuarioDAO) {
        this.boletoService = boletoService;
        this.usuarioDAO = usuarioDAO;
    }

    @GetMapping("/mis-boletos")
    public ResponseEntity<?> listarMisBoletos() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Usuario usuario = usuarioDAO.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado"));

        List<Boleto> boletos = boletoService.listarPorUsuario(usuario.getIdUsuario());

        return ResponseEntity.ok(boletos);
    }

    @PostMapping
    public ResponseEntity<?> crearBoleto(@RequestBody Boleto boleto) {
        try {
            System.out.println("=== INICIANDO CREACIÓN DE BOLETO ===");
            System.out.println("Boleto recibido: " + boleto.toString());

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            System.out.println("Usuario autenticado: " + email);

            Usuario usuario = usuarioDAO.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado: " + email));

            System.out.println("Usuario encontrado: " + usuario.getIdUsuario());

            boleto.setUsuario(usuario);
            System.out.println("Boleto después de set usuario: " + boleto.toString());

            Boleto nuevoBoleto = boletoService.crearBoleto(boleto);
            System.out.println("Boleto creado exitosamente: " + nuevoBoleto.getId_Boleto());

            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoBoleto);

        } catch (RuntimeException e) {
            System.err.println("ERROR en crearBoleto: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("ERROR INTERNO en crearBoleto: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno del servidor");
        }
    }
    @GetMapping
    public ResponseEntity<List<Boleto>> listarBoletos() {
        return ResponseEntity.ok(boletoService.listarBoletos());
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<Boleto> pagarBoleto(@PathVariable Long id) {
        Boleto pagado = boletoService.pagarBoleto(id);
        return ResponseEntity.ok(pagado);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<Boleto> cancelarBoleto(@PathVariable Long id) {
        Boleto cancelado = boletoService.cancelarBoleto(id);
        return ResponseEntity.ok(cancelado);
    }

    @GetMapping("/usuario/{id_usuario}")
    public ResponseEntity<List<Boleto>> listarPorUsuario(@PathVariable Long id_usuario) {
        return ResponseEntity.ok(boletoService.listarPorUsuario(id_usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarBoleto(@PathVariable Long id) {
        try {
            boletoService.eliminarBoleto(id);
            return ResponseEntity.ok("Boleto eliminado correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
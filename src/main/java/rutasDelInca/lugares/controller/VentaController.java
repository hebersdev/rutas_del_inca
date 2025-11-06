package rutasDelInca.lugares.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import rutasDelInca.lugares.model.Boleto;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.repository.UsuarioRepository;
import rutasDelInca.lugares.service.BoletoServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/boletos")
@CrossOrigin(origins = "http://localhost:4200")
public class VentaController {

    private final BoletoServiceImpl BoletoService;
    private final UsuarioRepository usuarioRepository;

    public VentaController(BoletoServiceImpl BoletoService, UsuarioRepository usuarioRepository) {
        this.BoletoService = BoletoService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public ResponseEntity<?> crearBoleto(@RequestBody Boleto boleto) {
        try {
            // Obtener el usuario autenticado del contexto de seguridad
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();

            // Buscar el usuario por username
            Usuario usuario = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Usuario autenticado no encontrado: " + username));

            // Asignar el usuario completo a la boleto
            boleto.setUsuario(usuario);

            // Crear la boleto
            Boleto nuevaBoleto = BoletoService.crearBoleto(boleto);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaBoleto);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno del servidor");
        }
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
}
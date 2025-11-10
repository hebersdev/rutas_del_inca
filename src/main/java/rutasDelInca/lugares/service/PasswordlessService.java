package rutasDelInca.lugares.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.model.CodigoTemporal;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.repository.CodigoTemporalRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Service
public class PasswordlessService {

    @Autowired
    private CodigoTemporalRepository codigoTemporalRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private RoleService roleService;

    private final Random random = new Random();
    private final Map<String, Usuario> usuariosTemporales = new HashMap<>();

    public void guardarUsuarioTemporal(String email, String password, String nombre) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPassword(password);
        usuario.setNombre(nombre);
        usuario.setEmailVerificado(false);

        UserRole rolUsuario = roleService.obtenerRolPorNombre(RoleName.ROLE_USUARIO)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USUARIO no encontrado"));
        usuario.setRoles(Set.of(rolUsuario));

        usuariosTemporales.put(email, usuario);
    }

    public void generarYEnviarCodigoVerificacion(String email) {
        codigoTemporalRepository.deleteExpirados(LocalDateTime.now());

        String codigo = String.format("%04d", random.nextInt(10000));
        CodigoTemporal codigoTemporal = new CodigoTemporal(
                email,
                codigo,
                LocalDateTime.now().plusMinutes(10)
        );
        codigoTemporalRepository.save(codigoTemporal);

        emailService.enviarCodigoPasswordless(email, codigo);
    }

    public Usuario verificarCodigoYGuardarUsuario(String email, String codigoIngresado) {
        CodigoTemporal codigoTemporal = codigoTemporalRepository
                .findByEmailAndCodigoAndUsadoFalse(email, codigoIngresado)
                .orElseThrow(() -> new RuntimeException("Código inválido o expirado"));

        if (codigoTemporal.getExpiracion().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Código expirado");
        }

        if (codigoTemporal.getIntentos() >= 3) {
            throw new RuntimeException("Demasiados intentos fallidos");
        }

        Usuario usuarioTemporal = usuariosTemporales.get(email);
        if (usuarioTemporal == null) {
            throw new RuntimeException("Registro no encontrado");
        }

        usuarioTemporal.setEmailVerificado(true);
        Usuario usuarioGuardado = usuarioService.guardarUsuario(usuarioTemporal);

        usuariosTemporales.remove(email);
        codigoTemporal.setUsado(true);
        codigoTemporalRepository.save(codigoTemporal);

        return usuarioGuardado;
    }

    public Usuario verificarCodigo(String email, String codigo) {
        CodigoTemporal codigoTemporal = codigoTemporalRepository
                .findByEmailAndCodigoAndUsadoFalse(email, codigo)
                .orElseThrow(() -> new RuntimeException("Código inválido o expirado"));

        if (codigoTemporal.getExpiracion().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Código expirado");
        }

        if (codigoTemporal.getIntentos() >= 3) {
            throw new RuntimeException("Demasiados intentos fallidos");
        }

        Usuario usuario = usuarioService.buscarPorEmail(email);
        usuario.setEmailVerificado(true);
        Usuario usuarioActualizado = usuarioService.guardarUsuario(usuario);

        codigoTemporal.setUsado(true);
        codigoTemporalRepository.save(codigoTemporal);

        return usuarioActualizado;
    }
}
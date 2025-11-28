package rutasDelInca.lugares.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.dao.CodigoTemporalDAO;
import rutasDelInca.lugares.model.CodigoTemporal;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.Usuario;

import java.time.LocalDateTime;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PasswordlessService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordlessService.class);

    @Autowired
    private CodigoTemporalDAO codigoTemporalDAO;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private RoleService roleService;

    private final Random random = new Random();
    private final Map<String, Usuario> usuariosTemporales = new HashMap<>();

    public void guardarUsuarioTemporal(String email, String password, String nombre) {
        logger.info("Guardando usuario temporal para: {}", email);
        
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPassword(password);
        usuario.setNombre(nombre);
        usuario.setEmailVerificado(false);

        UserRole rolUsuario = roleService.obtenerRolPorNombre(RoleName.ROLE_USUARIO)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USUARIO no encontrado"));
        
        Set<UserRole> roles = new HashSet<>();
        roles.add(rolUsuario);
        usuario.setRoles(roles);

        usuariosTemporales.put(email, usuario);
        logger.info("Usuario temporal guardado: {}", email);
    }

    public void generarYEnviarCodigoVerificacion(String email) {
        logger.info("Generando codigo para: {}", email);
        
        String codigo = String.format("%04d", random.nextInt(10000));
        logger.info("Codigo generado: {} para: {}", codigo, email);
        
        CodigoTemporal codigoTemporal = new CodigoTemporal();
        codigoTemporal.setEmail(email);
        codigoTemporal.setCodigo(codigo);
        codigoTemporal.setExpiracion(LocalDateTime.now().plusMinutes(10));
        codigoTemporal.setUsado(false);
        codigoTemporal.setIntentos(0);
        
        codigoTemporalDAO.save(codigoTemporal);
        logger.info("Codigo guardado en BD para: {}", email);
        
        emailService.enviarCodigoPasswordless(email, codigo);
        logger.info("Solicitud de envio de email completada para: {}", email);
    }

    public Usuario verificarCodigoYGuardarUsuario(String email, String codigoIngresado) {
        logger.info("Verificando codigo para: {}", email);
        
        CodigoTemporal codigoTemporal = codigoTemporalDAO
                .findByEmailAndCodigo(email, codigoIngresado)
                .orElseThrow(() -> {
                    logger.warn("Codigo no encontrado para: {}", email);
                    return new RuntimeException("Codigo invalido o expirado");
                });

        if (codigoTemporal.getExpiracion().isBefore(LocalDateTime.now())) {
            logger.warn("Codigo expirado para: {}", email);
            throw new RuntimeException("Codigo expirado");
        }

        if (codigoTemporal.isUsado()) {
            logger.warn("Codigo ya usado para: {}", email);
            throw new RuntimeException("Codigo ya utilizado");
        }

        Usuario usuarioTemporal = usuariosTemporales.get(email);
        if (usuarioTemporal == null) {
            logger.warn("Usuario temporal no encontrado para: {}", email);
            throw new RuntimeException("Registro no encontrado");
        }

        usuarioTemporal.setEmailVerificado(true);
        Usuario usuarioGuardado = usuarioService.guardarUsuario(usuarioTemporal);

        usuariosTemporales.remove(email);
        codigoTemporal.setUsado(true);
        codigoTemporalDAO.save(codigoTemporal);

        logger.info("Usuario verificado y guardado exitosamente: {}", email);
        return usuarioGuardado;
    }

    public void reenviarCodigoVerificacion(String email) {
        logger.info("Reenviando codigo para: {}", email);
        
        codigoTemporalDAO.deleteByEmail(email);
        generarYEnviarCodigoVerificacion(email);
        
        logger.info("Codigo reenviado para: {}", email);
    }

    public boolean existeUsuarioTemporal(String email) {
        return usuariosTemporales.containsKey(email);
    }

    public void limpiarUsuariosTemporalesExpirados() {
        LocalDateTime ahora = LocalDateTime.now();
        usuariosTemporales.entrySet().removeIf(entry -> {
            boolean expirado = ahora.isAfter(ahora.plusHours(24));
            if (expirado) {
                logger.info("Limpiando usuario temporal expirado: {}", entry.getKey());
            }
            return expirado;
        });
    }
}
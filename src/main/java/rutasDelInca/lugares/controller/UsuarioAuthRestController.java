package rutasDelInca.lugares.controller;

import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.service.RoleService;
import rutasDelInca.lugares.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class UsuarioRestAuthController {
    private final UsuarioService usuarioService;
    private final RoleService roleService;

    @Autowired
    public UsuarioRestAuthController(UsuarioService usuarioService, RoleService roleService) {
        this.usuarioService = usuarioService;
        this.roleService = roleService;
    }

    @GetMapping("/login")
    public String mostrarFormularioRegistro(@RequestParam(name = "exito", required = false) String exito,
                                            Model model) {
        Usuario usuario = new Usuario();
        model.addAttribute("usuarioRegister", usuario);

        model.addAttribute("listaRoles", roleService.listarRoles());
        if (exito != null) {
            model.addAttribute("exito", exito);
        }
        return "auth/login";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("usuarioRegister") Usuario usuario,
                                 BindingResult result,
                                 Model model) {

        // VALIDACIONES
        if (usuarioService.existeUsername(usuario)) {
            result.rejectValue("username", "error.usuario", "El nombre de usuario ya está en uso.");
        }

        if (usuarioService.existeEmail(usuario)) {
            result.rejectValue("email", "error.usuario", "El correo electrónico ya está registrado.");
        }

        if (result.hasErrors()) {
            model.addAttribute("listaRoles", roleService.listarRoles());
            return "auth/login";
        }

        try {
            if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
                for (UserRole r : roleService.listarRoles()) {
                    if ("ROLE_USUARIO".equals(r.getName().name())) {
                        usuario.getRoles().add(r);
                        break;
                    }
                }
            }

            usuarioService.guardarUsuario(usuario);

            String mensajeExito = "¡Usuario registrado exitosamente!";
            return "redirect:/auth/login?exito=" + java.net.URLEncoder.encode(
                    mensajeExito, java.nio.charset.StandardCharsets.UTF_8);

        } catch (Exception e) {
            model.addAttribute("listaRoles", roleService.listarRoles());
            model.addAttribute("error", "Error al registrar usuario: " + e.getMessage());
            return "auth/login";
        }
    }
}
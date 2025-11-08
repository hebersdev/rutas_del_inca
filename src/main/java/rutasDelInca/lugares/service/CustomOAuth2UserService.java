package rutasDelInca.lugares.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.security.UsuarioOAuth2;

import java.util.Set;
import java.util.UUID;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RoleService roleService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String nombre = oAuth2User.getAttribute("name");

        System.out.println("🔍 OAuth2 User - Email: " + email);
        System.out.println("🔍 OAuth2 User - Nombre: " + nombre);

        if (email == null) {
            throw new OAuth2AuthenticationException("Email no proporcionado");
        }

        Usuario usuario;
        try {
            usuario = usuarioService.buscarPorEmail(email);
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
            usuario = crearUsuarioDesdeOAuth2(email, nombre);
        }

        return new UsuarioOAuth2(usuario, oAuth2User.getAttributes());
    }

    private Usuario crearUsuarioDesdeOAuth2(String email, String nombre) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNombre(nombre != null ? nombre : email.split("@")[0]);
        usuario.setPassword(UUID.randomUUID().toString() + "-OAUTH2");

        UserRole rolUsuario = roleService.obtenerRolPorNombre(RoleName.ROLE_USUARIO)
                .orElseThrow(() -> new RuntimeException("Rol ROLE_USUARIO no encontrado"));

        usuario.setRoles(Set.of(rolUsuario));

        try {
            Usuario usuarioGuardado = usuarioService.guardarUsuario(usuario);
            return usuarioGuardado;
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear el usuario OAuth2: " + e.getMessage(), e);
        }
    }
}
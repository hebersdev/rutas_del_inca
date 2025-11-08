package rutasDelInca.lugares.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.model.UserRole;
import rutasDelInca.lugares.model.RoleName;
import rutasDelInca.lugares.security.UsuarioOAuth2;

import java.util.Set;
import java.util.UUID;

@Service
public class CustomOidcUserService extends OidcUserService {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RoleService roleService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getEmail();
        String nombre = oidcUser.getFullName();
        String givenName = oidcUser.getGivenName();
        String familyName = oidcUser.getFamilyName();

        if (email == null) {
            throw new OAuth2AuthenticationException("Email no proporcionado por Google");
        }

        Usuario usuario;
        try {
            usuario = usuarioService.buscarPorEmail(email);
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
            usuario = crearUsuarioDesdeGoogle(email, nombre, givenName, familyName);
        }

        return new UsuarioOAuth2(usuario, oidcUser.getAttributes(), oidcUser.getIdToken(), oidcUser.getUserInfo());
    }

    private Usuario crearUsuarioDesdeGoogle(String email, String nombre, String givenName, String familyName) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);

        if (nombre != null && !nombre.trim().isEmpty()) {
            usuario.setNombre(nombre);
        } else if (givenName != null && familyName != null) {
            usuario.setNombre(givenName + " " + familyName);
        } else {
            usuario.setNombre(email.split("@")[0]);
        }

        usuario.setPassword(UUID.randomUUID().toString() + "-OAUTH2");

        UserRole rolUsuario = roleService.obtenerRolPorNombre(RoleName.ROLE_USUARIO)
                .orElseGet(() -> {
                    System.out.println("⚠️ Rol ROLE_USUARIO no encontrado, creando...");
                    return roleService.crearRolSiNoExiste(RoleName.ROLE_USUARIO);
                });

        usuario.setRoles(Set.of(rolUsuario));
        System.out.println("🔍 Rol asignado: " + rolUsuario.getName());

        try {
            System.out.println("💾 Intentando guardar usuario en BD...");
            Usuario usuarioGuardado = usuarioService.guardarUsuario(usuario);

            return usuarioGuardado;
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear el usuario OIDC: " + e.getMessage(), e);
        }
    }
}
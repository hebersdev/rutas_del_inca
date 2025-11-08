package rutasDelInca.lugares.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import rutasDelInca.lugares.model.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String FRONTEND_REDIRECT_URL = "http://localhost:4200/auth/externa";
    private static final String DEFAULT_NAME = "Usuario";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        try {
            OAuthUserInfo userInfo = extractUserInfo(authentication);
            String token = generateJwtToken(userInfo);
            redirectToFrontend(response, token, userInfo);

        } catch (Exception e) {
            handleAuthenticationError(response, e);
        }
    }

    private OAuthUserInfo extractUserInfo(Authentication authentication) {
        String email;
        String nombre;
        List<String> roles;

        if (authentication.getPrincipal() instanceof DefaultOidcUser) {
            DefaultOidcUser oidcUser = (DefaultOidcUser) authentication.getPrincipal();
            email = oidcUser.getEmail();
            nombre = oidcUser.getFullName();
            roles = extractRolesFromAuthorities(oidcUser.getAuthorities());
            System.out.println("Usuario OIDC: " + email + " - Nombre: " + nombre);
        } else if (authentication.getPrincipal() instanceof UsuarioOAuth2) {
            UsuarioOAuth2 usuarioOAuth2 = (UsuarioOAuth2) authentication.getPrincipal();
            Usuario usuario = usuarioOAuth2.getUsuario();
            email = usuario.getEmail();
            nombre = usuario.getNombre();
            roles = extractRolesFromAuthorities(usuario.getAuthorities());
            System.out.println("Usuario OAuth2 personalizado: " + email + " - ID: " + usuario.getIdUsuario());
        } else {
            email = authentication.getName();
            nombre = DEFAULT_NAME;
            roles = extractRolesFromAuthorities(authentication.getAuthorities());
            System.out.println("Usuario genérico: " + email);
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalStateException("Email no puede ser nulo o vacío");
        }

        return new OAuthUserInfo(email, nombre, roles);
    }

    private List<String> extractRolesFromAuthorities(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }

    private String generateJwtToken(OAuthUserInfo userInfo) {
        String token = jwtUtil.generarToken(userInfo.email, userInfo.roles);
        return token;
    }

    private void redirectToFrontend(HttpServletResponse response, String token, OAuthUserInfo userInfo)
            throws IOException {

        String safeNombre = userInfo.nombre != null ? userInfo.nombre :
                userInfo.email.split("@")[0];

        String redirectUrl = String.format("%s?token=%s&email=%s&nombre=%s",
                FRONTEND_REDIRECT_URL,
                token,
                URLEncoder.encode(userInfo.email, StandardCharsets.UTF_8),
                URLEncoder.encode(safeNombre, StandardCharsets.UTF_8));

        System.out.println("🔗 Redirigiendo a: " + redirectUrl.replace(token, "TOKEN_OCULTO"));
        response.sendRedirect(redirectUrl);
    }

    private void handleAuthenticationError(HttpServletResponse response, Exception e) throws IOException {
        System.err.println("❌ Error en autenticación OAuth2: " + e.getMessage());
        e.printStackTrace();

        String errorRedirectUrl = String.format("%s?error=%s",
                FRONTEND_REDIRECT_URL,
                URLEncoder.encode("Error en autenticación: " + e.getMessage(), StandardCharsets.UTF_8));

        response.sendRedirect(errorRedirectUrl);
    }

    private static class OAuthUserInfo {
        String email;
        String nombre;
        List<String> roles;

        OAuthUserInfo(String email, String nombre, List<String> roles) {
            this.email = email;
            this.nombre = nombre;
            this.roles = roles;
        }
    }
}
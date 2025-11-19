package rutasDelInca.lugares.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import rutasDelInca.lugares.model.Usuario;
import rutasDelInca.lugares.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UsuarioService usuarioService;

    private static final String FRONTEND_BASE_URL = "http://localhost:4200";
    private static final String DEFAULT_NAME = "Usuario";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        try {
            OAuthUserInfo userInfo = extractUserInfo(authentication);
            Usuario usuario = usuarioService.buscarPorEmail(userInfo.email);
            List<String> rolesReales = usuario.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            String token = generateJwtToken(userInfo.email, rolesReales);
            redirectToFrontend(response, token, userInfo);

        } catch (UsernameNotFoundException e) {
            OAuthUserInfo userInfo = extractUserInfo(authentication);
            List<String> rolesPorDefecto = List.of("ROLE_USER", "ROLE_OAUTH_USER");
            String token = generateJwtToken(userInfo.email, rolesPorDefecto);
            redirectToFrontend(response, token, userInfo);
        } catch (Exception e) {
            redirectToFrontendWithError(response, e.getMessage());
        }
    }

    private OAuthUserInfo extractUserInfo(Authentication authentication) {
        String email;
        String nombre;

        if (authentication.getPrincipal() instanceof DefaultOidcUser) {
            DefaultOidcUser oidcUser = (DefaultOidcUser) authentication.getPrincipal();
            email = oidcUser.getEmail();
            nombre = oidcUser.getFullName();
        } else if (authentication.getPrincipal() instanceof UsuarioOAuth2) {
            UsuarioOAuth2 usuarioOAuth2 = (UsuarioOAuth2) authentication.getPrincipal();
            Usuario usuario = usuarioOAuth2.getUsuario();
            email = usuario.getEmail();
            nombre = usuario.getNombre();
        } else {
            email = authentication.getName();
            nombre = DEFAULT_NAME;
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalStateException("Email no puede ser nulo o vacío");
        }

        return new OAuthUserInfo(email, nombre, Collections.emptyList());
    }

    private String generateJwtToken(String email, List<String> roles) {
        return jwtUtil.generarToken(email, roles);
    }

    private void redirectToFrontend(HttpServletResponse response, String token, OAuthUserInfo userInfo)
            throws IOException {
        String safeNombre = userInfo.nombre != null ? userInfo.nombre : userInfo.email.split("@")[0];

        // Redirigir directamente a la página principal con parámetros OAuth
        String redirectUrl = String.format("%s/?token=%s&email=%s&nombre=%s&auth=google",
                FRONTEND_BASE_URL,
                URLEncoder.encode(token, StandardCharsets.UTF_8),
                URLEncoder.encode(userInfo.email, StandardCharsets.UTF_8),
                URLEncoder.encode(safeNombre, StandardCharsets.UTF_8));

        response.sendRedirect(redirectUrl);
    }

    private void redirectToFrontendWithError(HttpServletResponse response, String error) throws IOException {
        String redirectUrl = String.format("%s/?error=%s",
                FRONTEND_BASE_URL,
                URLEncoder.encode("Error en autenticación OAuth: " + error, StandardCharsets.UTF_8));
        response.sendRedirect(redirectUrl);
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
package rutasDelInca.lugares.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    
    private final List<String> excludedPaths = List.of(
        "/auth/**",
        "/oauth2/**", 
        "/login/**",
        "/error",
        "/api/public/**"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        
        return excludedPaths.stream()
                .anyMatch(excludedPath -> pathMatcher.match(excludedPath, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = authHeader.substring(7);
            
            if (isOAuth2Token(token)) {
                handleOAuth2Token(token, request);
            } else {
                handleNormalToken(token, request);
            }
            
        } catch (Exception e) {
            logger.error("Error en JWT Authentication Filter: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
    
    private boolean isOAuth2Token(String token) {
        try {
            List<String> roles = jwtUtil.getRolesFromToken(token);
            String authProvider = jwtUtil.getClaims(token).get("auth_provider", String.class);
            
            return "oauth2".equals(authProvider) || 
                   (roles != null && roles.contains("ROLE_OAUTH_USER"));
        } catch (Exception e) {
            return false;
        }
    }
    
    private void handleOAuth2Token(String token, HttpServletRequest request) {
        try {
            String email = jwtUtil.getUsernameFromToken(token);
            List<String> roles = jwtUtil.getRolesFromToken(token);
            
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails oauthUserDetails = createOAuth2UserDetails(email, roles);
                
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(oauthUserDetails, null, oauthUserDetails.getAuthorities());
                
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                
                logger.info("Usuario OAuth2 autenticado: " + email);
            }
        } catch (Exception e) {
            logger.warn("Error procesando token OAuth2: " + e.getMessage());
        }
    }
    
    private void handleNormalToken(String token, HttpServletRequest request) {
        try {
            String username = jwtUtil.getUsernameFromToken(token);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtUtil.validateToken(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    logger.info("Usuario normal autenticado: " + username);
                }
            }
        } catch (Exception e) {
            logger.warn("Usuario no encontrado en BD: " + e.getMessage());
        }
    }
    
    private UserDetails createOAuth2UserDetails(String email, List<String> roles) {
        return new org.springframework.security.core.userdetails.User(
            email,
            "OAUTH2_NO_PASSWORD",
            true, true, true, true,
            java.util.Collections.emptyList()
        );
    }
    
    private Claims getClaims(String token) {
        return jwtUtil.getClaims(token);
    }
}
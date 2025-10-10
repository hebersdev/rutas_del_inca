package rutasDelInca.lugares.security;

import rutasDelInca.lugares.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors().and()
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .and()
                .authorizeHttpRequests(authz -> authz
                        // Recursos públicos - PERMITIR ACCESO A RUTAS PRINCIPALES
                        .requestMatchers("/", "/index", "/auth/**", "/styles/**", "/scripts/**", "/img/**", "/cursos").permitAll()

                        // Rutas para administradores
                        .requestMatchers("/admin/curso/nuevo", "/admin/curso/guardar", "/admin/curso/editar/**", "/admin/curso/eliminar/**").hasRole("ADMIN")
                        .requestMatchers("/admin/curso/listar").hasAnyRole("ADMIN")
                        .requestMatchers("/admin/usuarios/**").permitAll() // ← Permitir temporalmente

                        // Rutas para administrador
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Rutas para usuarios
                        .requestMatchers("/usuario/**").hasAnyRole("ADMIN", "USUARIO")

                        // Cualquier otra petición requiere autenticación
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)  // Redirige al inicio después de login
                        .failureUrl("/auth/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout=true")  // Redirige al inicio después de logout
                        .permitAll()
                );

        http.authenticationProvider(authenticationProvider());

        return http.build();
    }
}
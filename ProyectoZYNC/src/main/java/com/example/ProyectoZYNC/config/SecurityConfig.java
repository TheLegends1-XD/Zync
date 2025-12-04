package com.example.ProyectoZYNC.config;

import com.example.ProyectoZYNC.dto.UsuarioDTO;
import com.example.ProyectoZYNC.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private UsuarioService usuarioService;

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(0) // Máxima prioridad para la API, excluyendo el registro
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher(new AndRequestMatcher(
                new AntPathRequestMatcher("/api/**"),
                new NegatedRequestMatcher(new AntPathRequestMatcher("/api/registro")),
                new NegatedRequestMatcher(new AntPathRequestMatcher("/api/publicaciones/**"))
            ))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/api/usuarios/auth").permitAll() // Permitir autenticación de API
                .anyRequest().authenticated() // Todas las demás rutas /api/** requieren autenticación
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    @Order(1) // Siguiente prioridad para la seguridad web (incluyendo registro y login)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Deshabilitar CSRF para la cadena web
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/", "/home", "/login", "/registro", "/api/registro", "/css/**", "/js/**", "/img/**", "/webjars/**", "/uploads/**", "/streams", "/comunidades", "/juegos").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/clips/*/stream").permitAll()
                .requestMatchers("/clips/upload").authenticated()
                .requestMatchers("/clips/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/publicaciones/*/comentarios").permitAll()
                .requestMatchers("/api/publicaciones/**").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    new AntPathRequestMatcher("/api/publicaciones/**")
                )
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(authenticationSuccessHandler())
                .failureHandler((request, response, exception) -> {
                    String referer = request.getHeader("Referer");
                    if (referer != null && referer.contains("/login")) {
                        response.sendRedirect("/login?error=invalid_credentials");
                    } else {
                        response.sendRedirect("/home?error=invalid_credentials");
                    }
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout") // URL para cerrar sesión
                .logoutSuccessUrl("/home") // Redirigir a home después de cerrar sesión
                .invalidateHttpSession(true) // Invalidar la sesión HTTP
                .deleteCookies("JSESSIONID") // Eliminar la cookie de sesión
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String username = authentication.getName();
            
            // Cargar el DTO del usuario en la sesión
            usuarioService.obtenerUsuarioPorUsername(username).ifPresent(usuario -> {
                UsuarioDTO usuarioDTO = UsuarioDTO.fromEntity(usuario);
                HttpSession session = request.getSession();
                session.setAttribute("usuario", usuarioDTO);
            });

            // Redirigir según el rol
            if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                response.sendRedirect("/admin");
            } else {
                response.sendRedirect("/home");
            }
        };
    }

    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(customUserDetailsService)
            .passwordEncoder(passwordEncoder());
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}

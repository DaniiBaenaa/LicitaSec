package com.licitasec.app.config;

import com.licitasec.app.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String CLIENTE = "CLIENTE";
    private static final String GESTOR = "GESTOR";
    private static final String ADMIN = "ADMIN";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Configuración CORS para el frontend React
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        config.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PATCH",
                "PUT",
                "DELETE",
                "OPTIONS"
            )
        );

        config.setAllowedHeaders(List.of("*"));

        // Permitir al frontend consultar el nombre del archivo
        config.setExposedHeaders(
            List.of("Content-Disposition")
        );

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    // Configuración de seguridad y permisos de la API
    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        JwtAuthFilter jwtAuthFilter
    ) throws Exception {

        return http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> cors
                .configurationSource(corsConfigurationSource())
            )

            // Autenticación sin sesiones de servidor
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Gestión de errores de autenticación y autorización
            .exceptionHandling(ex -> ex

                // Usuario sin autenticar: HTTP 401
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )

                // Usuario autenticado sin permisos: HTTP 403
                .accessDeniedHandler((request, response, denied) ->
                    response.setStatus(HttpStatus.FORBIDDEN.value())
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Autenticación
                .requestMatchers(
                    HttpMethod.POST, "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST, "/api/auth/logout"
                ).authenticated()

                // Consulta pública de convocatorias
                .requestMatchers(
                    HttpMethod.GET, "/api/convocatorias"
                ).permitAll()

                // Creación de convocatorias
                .requestMatchers(
                    HttpMethod.POST, "/api/convocatorias"
                ).hasRole(ADMIN)

                // Presentación de expedientes
                .requestMatchers(
                    HttpMethod.POST, "/api/expedientes"
                ).hasRole(CLIENTE)

                // Consulta de expedientes propios
                .requestMatchers(
                    HttpMethod.GET, "/api/expedientes/mios"
                ).hasRole(CLIENTE)

                // Consulta de todos los expedientes
                .requestMatchers(
                    HttpMethod.GET, "/api/expedientes"
                ).hasAnyRole(GESTOR, ADMIN)

                // Modificación del estado de expedientes
                .requestMatchers(
                    HttpMethod.PATCH, "/api/expedientes/*/estado"
                ).hasRole(GESTOR)

                // Subida de documentos
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/expedientes/*/documentos"
                ).hasRole(CLIENTE)

                // Consulta de documentos
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/expedientes/*/documentos"
                ).hasAnyRole(CLIENTE, GESTOR, ADMIN)

                // Descarga de documentos
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/documentos/*/descarga"
                ).hasAnyRole(CLIENTE, GESTOR, ADMIN)

                // Consulta de registros de auditoría
                .requestMatchers(
                    HttpMethod.GET, "/api/audit/**"
                ).hasRole(ADMIN)

                // Resto de peticiones
                .anyRequest().authenticated()
            )

            // Validación del token JWT
            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            .build();
    }
}
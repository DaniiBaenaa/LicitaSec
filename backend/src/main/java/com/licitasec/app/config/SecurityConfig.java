package com.licitasec.app.config;

import java.util.List;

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

import com.licitasec.app.security.JwtAuthFilter;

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

        config.setExposedHeaders(
            List.of("Content-Disposition")
        );

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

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

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )

                .accessDeniedHandler((request, response, denied) ->
                    response.setStatus(HttpStatus.FORBIDDEN.value())
                )
            )

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error").permitAll()

                .requestMatchers(
                    HttpMethod.POST, "/api/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST, "/api/auth/logout"
                ).authenticated()

                .requestMatchers(
                    HttpMethod.GET, "/api/convocatorias"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST, "/api/convocatorias"
                ).hasRole(ADMIN)

                .requestMatchers(
                    HttpMethod.POST, "/api/expedientes"
                ).hasRole(CLIENTE)

                .requestMatchers(
                    HttpMethod.GET, "/api/expedientes/mios"
                ).hasRole(CLIENTE)

                .requestMatchers(
                    HttpMethod.GET, "/api/expedientes"
                ).hasAnyRole(GESTOR, ADMIN)

                .requestMatchers(
                    HttpMethod.PATCH, "/api/expedientes/*/estado"
                ).hasRole(GESTOR)

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/expedientes/*/documentos"
                ).hasRole(CLIENTE)

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/expedientes/*/documentos"
                ).hasAnyRole(CLIENTE, GESTOR, ADMIN)

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/documentos/*/descarga"
                ).hasAnyRole(CLIENTE, GESTOR, ADMIN)

                .requestMatchers(
                    HttpMethod.GET, "/api/audit/**"
                ).hasRole(ADMIN)

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            .build();
    }
}
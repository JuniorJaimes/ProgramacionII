package com.juniorjaimes.practica1CyberShield.config;

import com.juniorjaimes.practica1CyberShield.security.ApiKeyAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Desactivamos CSRF porque no estamos usando sesiones de usuario tradicionales
                .csrf(csrf -> csrf.disable())

                // Configuramos la aplicación para que no guarde estado (Stateless)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Reglas de autorización de rutas
                .authorizeHttpRequests(auth -> auth
                        // Proteger TODOS los endpoints. Nadie entra sin pasar por el filtro.
                        .anyRequest().authenticated()
                )

                // ¡EL ACOPLE ESTRELLA! Metemos tu filtro perimetral antes del filtro por defecto de Spring
                .addFilterBefore(new ApiKeyAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
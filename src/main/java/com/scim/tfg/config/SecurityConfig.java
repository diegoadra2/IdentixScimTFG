package com.scim.tfg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

import static org.springframework.security.config.Customizer.withDefaults;

// Define que esta clase contiene configuraciones del sistema
@Configuration
// Activa la seguridad web en la aplicación
@EnableWebSecurity
public class SecurityConfig {

    // Configura los filtros de seguridad y accesos para las URLs
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Activa la configuración CORS definida más abajo
            .cors(withDefaults()) 
            // Desactiva la protección CSRF porque se usa una API REST sin sesiones de navegador
            .csrf(csrf -> csrf.disable()) 
            // Indica que no se guardarán sesiones en el servidor (cada petición es independiente)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Si falta autenticación, responde directamente con un error 401 (No Autorizado)
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )
            
            // Controla quién puede entrar a cada ruta
            .authorizeHttpRequests(auth -> auth
                
                // Permite consultas de control que hacen los navegadores de forma automática
                .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                // Obliga a estar logueado para gestionar grupos
                .requestMatchers("/scim/v2/Groups", "/scim/v2/Groups/**").authenticated() 
                // Obliga a estar logueado para gestionar usuarios
                .requestMatchers("/scim/v2/Users", "/scim/v2/Users/**").authenticated()
                // Bloquea cualquier otra ruta que no se haya especificado arriba
                .anyRequest().authenticated()
            )
            
            // Usa el método de autenticación básica (Usuario y Contraseña por cabecera)
            .httpBasic(basic -> basic
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            ); 

        return http.build();
    }

   
    // Define qué aplicaciones externas pueden conectarse a esta API
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Direcciones locales de Angular permitidas
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5000", "http://localhost:4200")); 
        // Operaciones HTTP permitidas para el frontend
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        // Datos y cabeceras permitidos en las peticiones
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
        // Permite el envío de las credenciales de acceso
        configuration.setAllowCredentials(true); 

        // Aplica todas las reglas anteriores a todas las rutas del sistema
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    // Configura el sistema para leer contraseñas en texto plano (sin encriptar)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }

    // Manejador central que se encarga de procesar el login de los usuarios
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
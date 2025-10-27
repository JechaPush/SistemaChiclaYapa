package com.example.SistemaChiclayapa.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {
    
    // Configuración de seguridad mínima para la aplicación.
    // - Se expone un bean PasswordEncoder que usa BCrypt para hashear contraseñas.
    // - El SecurityFilterChain aquí permite acceso a recursos estáticos y deja
    //   el resto de rutas abiertas (esto facilita el desarrollo y las pruebas).
    // Nota: En producción debería endurecerse esta configuración y habilitar CSRF
    //       / roles / restricciones según sea necesario.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/css/**", "/js/**", "/img/**").permitAll()
                .anyRequest().permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


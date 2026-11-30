package com.tpfintech.tpcuentas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Configuro el mecanismo de codificación segura de contraseñas.
@Configuration
public class PasswordConfig {

    // Registro BCrypt como componente para reutilizarlo en los servicios.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
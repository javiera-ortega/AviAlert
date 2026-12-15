package com.avialert.usuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * BCrypt: cada hash lleva su propio salt aleatorio y es lento a proposito (dificulta ataques
 * de fuerza bruta). Solo se usa el modulo spring-security-crypto, sin el filtro de seguridad.
 */
@Configuration
public class SeguridadConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

package com.banco.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Beans transversales de la aplicacion.
 * <p>
 * Se usa solo el modulo de cifrado de Spring Security (BCrypt) y no el starter completo:
 * la prueba no exige autenticacion, pero las contrasenas de los clientes no deben guardarse en texto plano.
 */
@Configuration
public class AppConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Banco")
                .description("Gestion de clientes, cuentas, movimientos y estado de cuenta")
                .version("1.0.0"));
    }
}

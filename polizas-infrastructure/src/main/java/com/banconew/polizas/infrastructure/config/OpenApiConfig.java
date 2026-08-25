package com.banconew.polizas.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentacion viva del API expuesta en /swagger-ui.html. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiDePolizas() {
        return new OpenAPI().info(new Info()
                .title("API de Polizas BancoNew")
                .version("1.0.0")
                .description("Sistema de gestion de polizas de seguros bajo arquitectura hexagonal")
                .contact(new Contact().name("Equipo de Arquitectura BancoNew"))
                .license(new License().name("Uso academico")));
    }
}

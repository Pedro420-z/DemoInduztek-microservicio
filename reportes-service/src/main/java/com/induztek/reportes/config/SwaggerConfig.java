package com.induztek.reportes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Datos que muestra la portada de Swagger UI (/swagger-ui.html).
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("Induztek - reportes-service")
                .version("1.1")
                .description("Consultas que combinan los otros servicios: historial de equipos, actas y protocolos atrasados."));
    }
}

package com.induztek.protocolos.config;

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
                .title("Induztek - protocolos-service")
                .version("1.1")
                .description("Protocolos de prueba y mantención, pruebas y mediciones, instrumentos, visitas y actas."));
    }
}

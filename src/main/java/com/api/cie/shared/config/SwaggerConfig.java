package com.api.cie.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("CIE10 - API")
                        .description("API de consulta de diagnósticos de la Clasificación Internacional de Enfermedades (CIE-10)")
                        .version("v1.0"));

    }

}

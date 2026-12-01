package com.example.hexagonal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI customerOpenApi() {
        return new OpenAPI().info(new Info().title("Cadastro de clientes").version("1.0.0"));
    }
}

package com.smartbudget.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI smartBudgetOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Budget Assistant API")
                        .version("0.1.0")
                        .description("API inteligente para controle financeiro com Spring AI, OpenAI e PostgreSQL.")
                        .license(new License().name("MIT")));
    }
}

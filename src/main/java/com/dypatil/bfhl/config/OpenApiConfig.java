package com.dypatil.bfhl.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger configuration for the BFHL API.
 * Access Swagger UI at: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bfhlOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BFHL REST API")
                        .description("D.Y.Patil Campus Hiring (June 2026) — Mixed array processing API. " +
                                "POST /bfhl accepts a JSON array of mixed inputs and returns categorized, " +
                                "analyzed data including number categorization, alphabet extraction, " +
                                "frequency analysis, and statistical summaries.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("D.Y.Patil Candidate")
                                .email("candidate@dypatil.edu"))
                        .license(new License()
                                .name("MIT License")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development"),
                        new Server().url("https://bfhl-api.onrender.com").description("Render Production")
                ));
    }
}

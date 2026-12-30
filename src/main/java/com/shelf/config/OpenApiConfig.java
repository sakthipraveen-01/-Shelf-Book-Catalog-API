package com.shelf.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shelfOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shelf – Book Discovery & Catalog API")
                        .description("RESTful Book Discovery and Catalog Management System built with Spring Boot, Spring Data JPA, MySQL, and Flyway.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Shelf API Team")
                                .email("support@shelf-api.local"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}

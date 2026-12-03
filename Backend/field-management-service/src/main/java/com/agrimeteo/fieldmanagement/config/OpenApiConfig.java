package com.agrimeteo.fieldmanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fieldManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AgriMeteo - Field Management Service")
                        .version("1.0.0")
                        .description("REST API for agricultural parcel management"))
                .servers(List.of(
                        new Server()
                                .url("/")
                                .description("Current API server")
                ));
    }
}
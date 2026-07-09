package com.example.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

// PAIN POINT (Library API break: springdoc 1.x -> 2.x):
// In springdoc-openapi 2.x this class moves to:
//   org.springdoc.core.models.GroupedOpenApi
// and the Maven coordinate changes to springdoc-openapi-starter-webmvc-ui (2.x).
// The io.swagger.v3.oas.models.* types below are unchanged across versions.
import org.springdoc.core.GroupedOpenApi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventoryOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Inventory Platform API")
                .version("1.0.0")
                .description("REST API for products and orders. See /services/inventory?wsdl for the SOAP endpoint."));
    }

    @Bean
    public GroupedOpenApi inventoryApi() {
        return GroupedOpenApi.builder()
                .group("inventory")
                .pathsToMatch("/api/**")
                .build();
    }
}

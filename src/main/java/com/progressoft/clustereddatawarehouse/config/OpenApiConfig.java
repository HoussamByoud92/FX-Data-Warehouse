package com.progressoft.clustereddatawarehouse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fxDataWarehouseOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FX Data Warehouse API")
                        .description("REST API for importing and managing Foreign Exchange deal data for Bloomberg")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Houssam Byoud")
                                .email("byoudhoussam@gmail.com")));
    }
}

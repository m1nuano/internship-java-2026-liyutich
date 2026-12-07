package com.demo.senla.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI travelServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Travel Service API")
                        .version("1.0")
                        .description("Employees, departments, travel requests and transport"))
                .components(new Components().addSecuritySchemes("cookieAuth",
                        new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE)
                                .name(SecurityConfig.ACCESS_TOKEN_COOKIE)))
                .addSecurityItem(new SecurityRequirement().addList("cookieAuth"));
    }
}

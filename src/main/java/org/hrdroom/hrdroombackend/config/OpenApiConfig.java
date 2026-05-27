package org.hrdroom.hrdroombackend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HRDRoom API")
                        .version("1.0")
                        .summary("HRDRoom Backend API - Core Services for Learning Management and Classroom Collaboration")
                        .description("The HRDRoom Backend API provides a comprehensive suite of services to support academic environments. " +
                                "It includes features for managing academic years, classroom assignments, assessments, student submissions, and real-time chat. " +
                                "Built with Spring Boot and integrated with Keycloak for secure authentication, it powers the HRDRoom platform to enhance educational workflows and student engagement.")
                )
                .servers(List.of(
                        new Server()
                                .url("/")
                                .description("Default server"),
                        new Server()
                                .url("https://api.yannvanneth.dev")
                                .description("Production server")
        ));
    }
}

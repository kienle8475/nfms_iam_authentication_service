package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {
    
    @Value("${swagger.server-url:http://localhost:8080}")
    private String serverUrl;
    
    @Value("${swagger.server-name:IAM API}")
    private String serverName;
    
    @Value("${swagger.server-description:IAM Authentication Service API}")
    private String serverDescription;
    
    @Value("${swagger.server-version:1.0.0}")
    private String serverVersion;
    
    @Value("${swagger.server-contact-name:IAM API Team}")
    private String contactName;
    
    @Value("${swagger.server-contact-email:iam@gmail.com}")
    private String contactEmail;
    
    @Value("${swagger.server-contact-url:http://localhost:8080}")
    private String contactUrl;
    
    @Value("${swagger.server-license-name:MIT License}")
    private String licenseName;
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(serverName)
                        .description(serverDescription)
                        .version(serverVersion)
                        .contact(new Contact()
                                .name(contactName)
                                .email(contactEmail)
                                .url(contactUrl))
                        .license(new License()
                                .name(licenseName)
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url(serverUrl)
                                .description("Development server")
                ));
    }
} 
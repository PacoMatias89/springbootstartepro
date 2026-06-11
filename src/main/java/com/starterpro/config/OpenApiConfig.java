package com.starterpro.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Swagger UI metadata and the Bearer token security scheme.
 * Access the UI at <a href="http://localhost:8080/swagger-ui.html">/swagger-ui.html</a>.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Spring Boot Starter Pro API",
                version = "1.0.0",
                description = "Production-ready boilerplate with JWT authentication and CRUD example",
                contact = @Contact(name = "Your Name", email = "you@example.com"),
                license = @License(name = "MIT")
        ),
        servers = @Server(url = "/", description = "Default server")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {}

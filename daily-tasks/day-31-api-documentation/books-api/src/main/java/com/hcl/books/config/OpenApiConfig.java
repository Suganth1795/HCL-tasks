package com.hcl.books.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "HCL Library Books API",
                version = "1.0.0",
                description = "RESTful API for managing library books with OpenAPI 3.0 documentation and Swagger UI.",
                contact = @Contact(name = "Library API Team", email = "library-api@example.com")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development Server")
        }
)
public class OpenApiConfig {
}

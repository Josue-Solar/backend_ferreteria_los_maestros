package cl.duoc.maestros.security;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

// Agrega el boton "Authorize" en Swagger para pegar el token JWT
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "API Ferretería Los Maestros", version = "1.0",
                description = "Servicios REST de la ferretería (Spring Boot + MySQL). "
                        + "Para probar los endpoints protegidos: POST /api/auth/login, copia el token "
                        + "y pégalo en el botón Authorize."),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}

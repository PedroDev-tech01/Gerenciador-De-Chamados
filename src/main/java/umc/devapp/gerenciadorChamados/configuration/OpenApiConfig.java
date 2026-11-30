package umc.devapp.gerenciadorChamados.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentação interativa em /swagger-ui.html. Clique em "Authorize" e cole o token JWT.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Gerenciador de Chamados",
                version = "1.0.0",
                description = "API para abertura e acompanhamento de chamados de manutenção e de vendas."),
        security = @SecurityRequirement(name = "bearer"))
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}

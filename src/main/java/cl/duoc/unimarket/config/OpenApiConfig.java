package cl.duoc.unimarket.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en http://localhost:8080/swagger-ui.html (boton "Authorize" para pegar el token JWT). */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI unimarketOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("UniMarket API")
                        .version("v1")
                        .description("API REST del marketplace estudiantil UniMarket (DSY1104 - Evaluación 3). "
                                + "Autenticación con JWT y roles: admin, vendedor y cliente.")
                        .contact(new Contact().name("Equipo UniMarket - Duoc UC")))
                .components(new Components().addSecuritySchemes(ESQUEMA,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }

    @Bean
    public GroupedOpenApi apiV1() {
        return GroupedOpenApi.builder().group("v1").pathsToMatch("/api/v1/**").build();
    }
}

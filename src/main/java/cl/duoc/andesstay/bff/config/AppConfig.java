package cl.duoc.andesstay.bff.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig {

	@Bean
	WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}

	@Bean
	OpenAPI bffOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("AndesStay BFF API")
						.version("1.0")
						.description("Backend-for-Frontend: JWT validation, roles 401/403, proxy a catalog/reservations."))
				.addSecurityItem(new SecurityRequirement().addList("bearer-jwt"))
				.components(new Components().addSecuritySchemes("bearer-jwt",
						new SecurityScheme()
								.name("bearer-jwt")
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")));
	}

	@Bean
	WebMvcConfigurer corsConfigurer(@Value("${app.cors.allowed-origins}") String allowedOrigins) {
		String[] origins = parseAllowedOrigins(allowedOrigins);
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/api/**")
						.allowedOrigins(origins)
						.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
						.allowedHeaders("Authorization", "Content-Type")
						.allowCredentials(false);
			}
		};
	}

	static String[] parseAllowedOrigins(String configured) {
		if (configured == null || configured.isBlank()) {
			throw new IllegalArgumentException("app.cors.allowed-origins must not be blank");
		}
		String[] origins = Arrays.stream(configured.split(","))
				.map(String::trim)
				.filter(origin -> !origin.isEmpty())
				.toArray(String[]::new);
		if (origins.length == 0) {
			throw new IllegalArgumentException("app.cors.allowed-origins must not be blank");
		}
		for (String origin : origins) {
			if (origin.indexOf('*') >= 0) {
				throw new IllegalArgumentException("CORS origin must not contain '*'");
			}
		}
		return origins;
	}
}

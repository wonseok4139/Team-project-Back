package org.kosmo.kbookprojbe.common.config;

// SwaggerConfig.java

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI customOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("User Management API")
						.version("1.0.0")
						.description("Spring Boot 3.5.5 + JWT + MyBatis를 사용한 사용자 관리 REST API")
						.contact(new Contact()
								.name("API Support")
								.email("support@example.com"))
						.license(new License()
								.name("Apache 2.0")
								.url("http://springdoc.org")))
				.addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
				.components(new Components()
						.addSecuritySchemes("bearerAuth",
								new SecurityScheme()
										.type(SecurityScheme.Type.HTTP)
										.scheme("bearer")
										.bearerFormat("JWT")
										.description("JWT 토큰을 입력하세요 (Bearer 제외)")));
	}
}



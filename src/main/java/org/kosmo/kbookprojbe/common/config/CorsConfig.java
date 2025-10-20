package org.kosmo.kbookprojbe.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

	//프론트엔드 도메인에서의 접근 허용
	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**") //.addMapping("/api/**") // api 하위 모든 요청에 대해서
				.allowedOrigins("http://localhost:3000", "http://localhost:5173")
				.allowedMethods("*") //.allowedMethods("GET", "POST", "PUT", "DELETE")
				.allowedHeaders("Authorization", "Content-Type", "Accept") // 헤더 명시적 허용
				.allowCredentials(true);
	}

}

package org.kosmo.kbookprojbe.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// 정적 리소스는 그대로 처리
		registry
				.addResourceHandler("/**")
				.addResourceLocations("classpath:/static/")
				.resourceChain(true);
		//swagger UI 리소스 핸들러 추가
		registry.addResourceHandler("/swagger-ui/**")
				.addResourceLocations("classpath:/META-INF/resources/webjars/springdoc-ui/");
	}


	@Override
	public void addViewControllers(ViewControllerRegistry registry) {
		// 모든 경로를 index.html로 포워딩 (React Router 처리)
		// >> React 라우팅 대응: 존재하지 않는 경로는 index.html 반환
		registry.addViewController("/{spring:\\w+}")
				.setViewName("forward:/index.html");
		registry.addViewController("/**/{spring:\\w+}")
				.setViewName("forward:/index.html");
//		-registry.addViewController("/{spring:\\w+}/**{spring:?!(\\.js|\\.css)$}")
//				-.setViewName("forward:/index.html");
	}
}
package com.trippick.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**").allowedOrigins("http://localhost:5173") // 프론트엔드 주소 허용
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS").allowedHeaders("*").allowCredentials(true)
				.maxAge(3600);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		String resourceLocation = uploadDir;
		if (!resourceLocation.endsWith("/")) {
			resourceLocation += "/";
		}
		// 경로 앞에 'file:///'를 붙여서 운영체제 상관없이 파일 프로토콜로 인식되게 함
		if (!resourceLocation.startsWith("file:")) {
			resourceLocation = "file:///" + resourceLocation;
		}

		registry.addResourceHandler("/uploads/**").addResourceLocations(resourceLocation);
	}

//	@Override
//	public void addResourceHandlers(ResourceHandlerRegistry registry) {
//		registry.addResourceHandler("/uploads/**") // 웹 접근 경로
//			.addResourceLocations("file:" + uploadDir); // 실제 저장 경로
//	}
}

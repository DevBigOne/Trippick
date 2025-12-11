package com.trippick.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
<<<<<<< HEAD
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
=======
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
<<<<<<< HEAD
	
=======

>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
				// 1. CSRF 보호 비활성화
				.csrf(csrf -> csrf.disable())

				// 2. HTTP 기본 인증 비활성화
				.httpBasic(basic -> basic.disable())

<<<<<<< HEAD
				// 3. 세션 관리 설정
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
				.exceptionHandling(exception -> exception
						.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
=======
				// 3. 세션 관리 설정 
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
				.exceptionHandling(exception -> exception 
						.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
				)
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
				// 4. HTTP 요청에 대한 인가(Authorization) 규칙 설정
				.authorizeHttpRequests(authorize -> authorize
						// '/api/auth/**' 경로와 하위 모든 경로는 인증 없이 허용
						.requestMatchers("/api/auth/**").permitAll()
						// 그 외 모든 요청은 반드시 인증을 거쳐야 함
						.anyRequest().authenticated());
		return http.build();
	}
<<<<<<< HEAD
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
	    return configuration.getAuthenticationManager();
	}
	
=======
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
}

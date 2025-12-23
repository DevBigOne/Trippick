package com.trippick.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter; // 필터 주입

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // CORS 설정 적용
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                // JWT 필터 등록 (UsernamePasswordAuthenticationFilter 앞에서 실행)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(authorize -> authorize
                        // 1. 관리자 전용
                        .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")
                        
                        // 2. 인증이 반드시 필요한 경로 (순서 중요: /api/plans/** 보다 먼저 와야 함)
                        .requestMatchers("/api/plans/my").authenticated()
                        
                        // 3. 공개 허용 경로 (비회원 접근 가능)
                        .requestMatchers(
                            "/api/auth/**", 
                            "/api/attractions/**", 
                            "/api/notices/**",
                            "/uploads/**", 
                            "/ws-stomp/**", 
                            "/api/ai/**",
                            "/api/plans/public", 
                            "/api/plans/hot",
                            "/api/plans/*/view"
                        ).permitAll()
                        
                        // 4. 특정 엔티티 조회(GET) 허용
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/plans/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/comments/**").permitAll()
                        
                        .anyRequest().authenticated());

        return http.build();
    }

    // CORS 설정 빈 등록
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173")); // 프론트엔드 주소 허용
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")); // 허용할 HTTP
                                                                                                            // 메서드
        configuration.setAllowedHeaders(Arrays.asList("*")); // 모든 헤더 허용
        configuration.setAllowCredentials(true); // 쿠키/인증정보 허용
        configuration.setMaxAge(3600L); // Preflight 캐싱 시간 (1시간)

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 모든 경로에 대해 적용
        return source;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}

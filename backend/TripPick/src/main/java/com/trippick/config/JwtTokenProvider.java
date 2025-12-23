package com.trippick.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JwtTokenProvider {
        private SecretKey secretKey;

        @Value("${jwt.secret}")
        private String secretString;

        @Value("${jwt.expiration-ms}")
        private long expirationInMs;

        private JwtParser jwtParser;

        private final UserDetailsService userDetailsService;

        public JwtTokenProvider(UserDetailsService userDetailsService) {
             this.userDetailsService = userDetailsService;
        }

        @PostConstruct
        protected void init() {
                byte[] keyBytes = Decoders.BASE64.decode(secretString);
                this.secretKey = Keys.hmacShaKeyFor(keyBytes);
                this.jwtParser = Jwts.parser().verifyWith(this.secretKey).build();
        }

        public String generateToken(Authentication authentication) {
                com.trippick.model.User user = (com.trippick.model.User) authentication.getPrincipal();
                Date now = new Date();
                Date expiryDate = new Date(now.getTime() + expirationInMs);

                return Jwts.builder()
                                .subject(user.getUsername())
                                .claim("nickname", user.getNickname())
                                .claim("user_email", user.getEmail())
                                .claim("profile_image", user.getProfileImage())
                                .claim("role", user.getRole()) // role 필드를 직접 사용
                                .issuedAt(now)
                                .expiration(expiryDate)
                                .signWith(secretKey).compact();
        }

        public String getUsernameFromToken(String token) {
                return jwtParser.parseSignedClaims(token).getPayload().getSubject();
        }

        public Authentication getAuthentication(String token) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(getUsernameFromToken(token));
                return new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
        }
}

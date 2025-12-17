package com.trippick.model;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class User implements UserDetails {
     private Long id;
     private String username; // 아이디 (로그인용)
     private String nickname; // 닉네임 (화면 표시용)
     private String email; // 이메일
     private String password; // 암호화된 비밀번호
     private Boolean emailVerified; // 이메일 인증 여부
     private String profileImage; // 프로필 이미지 URL
     private String status; // 계정 상태 
     private LocalDateTime createdAt;
     private LocalDateTime updatedAt;
     private LocalDateTime lastLoginAt;

     @Override
     public Collection<? extends GrantedAuthority> getAuthorities() {
          return Collections.emptyList(); // 역할(Role) 기반 인증 시 수정 필요
     }

     @Override
     public boolean isAccountNonExpired() {
          return true;
     }

     @Override
     public boolean isAccountNonLocked() {
          return true;
     }

     @Override
     public boolean isCredentialsNonExpired() {
          return true;
     }

     @Override
     public boolean isEnabled() {
          return "ACTIVE".equals(this.status);
     }
}

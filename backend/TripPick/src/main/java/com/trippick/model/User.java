package com.trippick.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class User {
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
 }

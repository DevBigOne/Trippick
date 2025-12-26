package com.trippick.service;

public interface EmailService {
     // 인증 이메일 발송
     void sendVerificationEmail(String to, String verificationCode, String subject, String text);
     
     // 임시 비밀번호 이메일 발송
     void sendTemporaryPasswordEmail(String to, String temporaryPassword);
     
     // 환영 이메일 발송
     void sendWelcomeEmail(String to, String nickname);
}
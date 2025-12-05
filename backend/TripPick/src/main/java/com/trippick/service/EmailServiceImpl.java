package com.trippick.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value; 

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

	private final JavaMailSender emailSender;
	
	@Value("${spring.mail.username}")
	private String fromAddress;
	 
	@Override
	public void sendVerificationEmail(String to, String verificationCode) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(to);
		message.setSubject("[TripPick] 회원가입 이메일 인증 코드입니다.");

		String text = "TripPick에 가입해주셔서 감사합니다.\n" + "인증 코드: " + verificationCode + "\n" + "이 코드를 회원가입 창에 입력해주세요.";
		message.setText(text);

		try {
			emailSender.send(message);
			System.out.println("인증 메일이 성공적으로 발송되었습니다.");
		} catch (Exception e) {
			System.err.println("메일 발송 중 오류가 발생했습니다: " + e.getMessage());

			throw new RuntimeException("메일 발송에 실패했습니다.", e);
		}
	}

	@Override
	public void sendTemporaryPasswordEmail(String to, String temporaryPassword) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(fromAddress);
		message.setTo(to);
		message.setSubject("[TripPick] 임시 비밀번호가 발급되었습니다.");

		String text = "TripPick 임시 비밀번호 안내입니다.\n" + "임시 비밀번호: " + temporaryPassword + "\n" + "로그인 후 반드시 비밀번호를 변경해주세요.";
		message.setText(text);

		try {
			emailSender.send(message);
			System.out.println("임시 비밀번호 메일이 성공적으로 발송되었습니다.");
		} catch (Exception e) {
			System.err.println("임시 비밀번호 메일 발송 중 오류가 발생했습니다: " + e.getMessage());
			throw new RuntimeException("임시 비밀번호 메일 발송에 실패했습니다.", e);
		}
	}
}

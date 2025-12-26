package com.trippick.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.JavaMailSender;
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
	public void sendVerificationEmail(String to, String verificationCode, String subject, String text) {
		MimeMessage message = emailSender.createMimeMessage();
		
		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(fromAddress);
			helper.setTo(to);
			helper.setSubject(subject); // 넘겨받은 친절한 제목 사용

			String htmlContent = 
				"<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 40px; border: 1px solid #f0f0f0; border-radius: 20px;'>" +
				"  <h2 style='color: #0f172a; font-size: 28px; font-weight: 900; letter-spacing: -1px; margin-bottom: 10px;'>TripPick</h2>" +
				"  <h3 style='color: #2563eb; font-size: 18px; font-weight: bold; margin-bottom: 25px;'>" + subject + "</h3>" + 
				"  <p style='color: #475569; font-size: 16px; line-height: 1.6;'>안녕하세요! 당신만의 특별한 여행을 위한 <b>TripPick</b>입니다.</p>" +
				"  <p style='color: #475569; font-size: 16px; line-height: 1.6;'>본 메일은 회원가입을 위한 본인 확인 인증 메일입니다. 아래의 인증 코드를 가입 화면에 입력하여 절차를 완료해 주세요.</p>" +
				"  <div style='background-color: #f8fafc; border-radius: 16px; padding: 30px; text-align: center; margin: 30px 0; border: 1px solid #e2e8f0;'>" +
				"    <span style='color: #475569; font-size: 12px; font-weight: bold; text-transform: uppercase; letter-spacing: 2px;'>Verification Code</span>" +
				"    <h3 style='color: #2563eb; font-size: 42px; font-weight: 900; margin: 10px 0; letter-spacing: 8px;'>" + verificationCode + "</h3>" +
				"  </div>" +
				"  <p style='color: #94a3b8; font-size: 13px; line-height: 1.6;'>* 인증 코드는 발송 후 3분간 유효합니다.<br/>" +
				"  * 본인이 요청하지 않은 경우, 이 메일을 무시하셔도 됩니다.</p>" +
				"  <div style='border-top: 1px solid #f1f5f9; margin-top: 40px; padding-top: 20px; color: #cbd5e1; font-size: 12px; text-align: center;'>" +
				"    © 2025 TripPick Official Team. All rights reserved." +
				"  </div>" +
				"</div>";

			helper.setText(htmlContent, true);
			emailSender.send(message);
			System.out.println("HTML 인증 메일이 성공적으로 발송되었습니다.");
		} catch (Exception e) {
			System.err.println("메일 발송 중 오류가 발생했습니다: " + e.getMessage());
			throw new RuntimeException("메일 발송에 실패했습니다.", e);
		}
	}

	@Override
	public void sendTemporaryPasswordEmail(String to, String temporaryPassword) {
		MimeMessage message = emailSender.createMimeMessage();
		
		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(fromAddress);
			helper.setTo(to);
			helper.setSubject("[TripPick] 임시 비밀번호 발급 안내");

			String htmlContent = 
				"<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 40px; border: 1px solid #f0f0f0; border-radius: 20px;'>" +
				"  <h2 style='color: #0f172a; font-size: 28px; font-weight: 900; letter-spacing: -1px; margin-bottom: 20px;'>TripPick</h2>" +
				"  <p style='color: #475569; font-size: 16px; line-height: 1.6;'>안녕하세요, TripPick입니다. 요청하신 임시 비밀번호를 발급해 드립니다.</p>" +
				"  <div style='background-color: #fff1f2; border-radius: 16px; padding: 30px; text-align: center; margin: 30px 0; border: 1px solid #fecdd3;'>" +
				"    <span style='color: #e11d48; font-size: 12px; font-weight: bold; text-transform: uppercase; letter-spacing: 2px;'>Temporary Password</span>" +
				"    <h3 style='color: #e11d48; font-size: 32px; font-weight: 900; margin: 10px 0;'>" + temporaryPassword + "</h3>" + 
				"  </div>" +
				"  <p style='color: #475569; font-size: 14px; line-height: 1.6;'>보안을 위해 <b>로그인 후 마이페이지에서 반드시 비밀번호를 변경</b>해 주시기 바랍니다.</p>" +
				"  <div style='border-top: 1px solid #f1f5f9; margin-top: 40px; padding-top: 20px; color: #cbd5e1; font-size: 12px; text-align: center;'>" +
				"    © 2025 TripPick Official Team. All rights reserved." +
				"  </div>" +
				"</div>";

			helper.setText(htmlContent, true);
			emailSender.send(message);
			System.out.println("임시 비밀번호 메일이 성공적으로 발송되었습니다.");
		} catch (Exception e) {
			System.err.println("임시 비밀번호 메일 발송 중 오류가 발생했습니다: " + e.getMessage());
			throw new RuntimeException("임시 비밀번호 메일 발송에 실패했습니다.", e);
		}
	}

	@Override
	public void sendWelcomeEmail(String to, String nickname) {
		MimeMessage message = emailSender.createMimeMessage();
		
		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom(fromAddress);
			helper.setTo(to);
			helper.setSubject("[TripPick] " + nickname + "님, TripPick의 가족이 되신 것을 환영합니다!");

			String htmlContent = 
				"<div style='font-family: \"Pretendard\", sans-serif; max-width: 600px; margin: 0 auto; padding: 50px; border: 1px solid #f1f5f9; border-radius: 32px; background-color: #ffffff;'>" +
				"  <div style='text-align: center; margin-bottom: 40px;'>" +
				"    <h1 style='color: #0f172a; font-size: 32px; font-weight: 900; letter-spacing: -1.5px; margin: 0;'>TripPick</h1>" +
				"    <div style='width: 40px; h-height: 4px; background-color: #2563eb; margin: 15px auto; border-radius: 2px;'></div>" +
				"  </div>" +
				"  <h2 style='color: #1e293b; font-size: 24px; font-weight: 800; line-height: 1.4; margin-bottom: 20px; text-align: center;'>" + nickname + "님,<br/>함께 여행을 떠나볼까요?</h2>" +
				"  <p style='color: #475569; font-size: 16px; line-height: 1.8; margin-bottom: 30px; text-align: center; break-keep: auto;'>" +
				"    TripPick의 회원이 되신 것을 진심으로 환영합니다!<br/>" +
				"    이제 당신만의 특별한 여행 계획을 세우고,<br/>" +
				"    다른 여행자들과 소중한 순간을 공유해 보세요." +
				"  </p>" +
				"  <div style='background-color: #f8fafc; border-radius: 24px; padding: 30px; margin-bottom: 40px;'>" +
				"    <h4 style='color: #0f172a; font-size: 14px; font-weight: 800; margin: 0 0 15px 0; text-transform: uppercase; letter-spacing: 1px;'>TripPick 즐기는 방법</h4>" +
				"    <ul style='color: #64748b; font-size: 14px; line-height: 2; padding-left: 20px; margin: 0;'>" +
				"      <li>나만의 커스텀 여행 플래너 작성</li>" +
				"      <li>다른 여행자의 플랜 <b>Fork</b>하여 내 것으로 만들기</li>" +
				"      <li>전국 방방곡곡 실시간 핫플레이스 탐색</li>" +
				"    </ul>" +
				"  </div>" +
				"  <div style='text-align: center;'>" +
				"    <a href=\"#\" style='display: inline-block; background-color: #0f172a; color: #ffffff; padding: 18px 40px; border-radius: 16px; font-weight: 800; text-decoration: none; font-size: 16px; box-shadow: 0 10px 20px rgba(0,0,0,0.1);'>TripPick 시작하기</a>" +
				"  </div>" +
				"  <div style='border-top: 1px solid #f1f5f9; margin-top: 50px; padding-top: 30px; color: #94a3b8; font-size: 12px; text-align: center;'>" +
				"    본 메일은 발신 전용이며 문의사항은 고객센터를 이용해 주세요.<br/>" +
				"    © 2025 TripPick Official Team. All rights reserved." +
				"  </div>" +
				"</div>";

			helper.setText(htmlContent, true);
			emailSender.send(message);
			System.out.println("환영 메일이 성공적으로 발송되었습니다.");
		} catch (Exception e) {
			System.err.println("환영 메일 발송 중 오류 발생: " + e.getMessage());
		}
	}
}
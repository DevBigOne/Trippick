package com.trippick.service;

public interface EmailService {
	void sendVerificationEmail(String to, String verificationCode, String subject, String text);
	void sendTemporaryPasswordEmail(String to, String temporaryPassword);
}

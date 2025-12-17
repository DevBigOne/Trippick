package com.trippick.service;

public interface EmailService {
	void sendVerificationEmail(String to, String verificationCode);
	void sendTemporaryPasswordEmail(String to, String temporaryPassword);
}

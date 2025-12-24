package com.trippick.controller;

import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.config.JwtTokenProvider;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.request.EmailVerificationRequest;
import com.trippick.dto.request.FindIdRequest;
import com.trippick.dto.request.ResetPasswordRequest;
import com.trippick.dto.response.JwtAuthenticationResponse;
import com.trippick.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UserService userService;
	private final AuthenticationManager authenticationManager;
	private final JwtTokenProvider tokenProvider;

	/**
	 * 회원가입
	 */
	@PostMapping("/signup")
	public ResponseEntity<?> signupUser(@RequestBody UserSignUpDto userSignUpDto) {
		try {
			userService.registerUser(userSignUpDto);
			return ResponseEntity.status(HttpStatus.CREATED)
					.body("회원가입 성공적으로 완료되었습니다.");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	/**
	 * 아이디(username) 중복 확인
	 */
	@GetMapping("/check-username")
	public ResponseEntity<?> checkUsername(@RequestParam String username) {
		if (userService.isUsernameAvailable(username)) {
			return ResponseEntity.ok().build();
		} else {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

	/**
	 * 닉네임(nickname) 중복 확인
	 */
	@GetMapping("/check-nickname")
	public ResponseEntity<?> checkNickname(@RequestParam String nickname) {
		if (userService.isNicknameAvailable(nickname)) {
			return ResponseEntity.ok().build();
		} else {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

	/**
	 * 로그인 → JWT 발급
	 */
	@PostMapping("/login")
	public ResponseEntity<?> authenticateUser(@RequestBody UserLoginDto loginRequest) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							loginRequest.getUsername(),
							loginRequest.getPassword()
					)
			);
			SecurityContextHolder.getContext().setAuthentication(authentication);
			String jwt = tokenProvider.generateToken(authentication);
			return ResponseEntity.ok(new JwtAuthenticationResponse(jwt));
		} catch (org.springframework.security.core.AuthenticationException e) {
			String message = "아이디 또는 비밀번호가 올바르지 않습니다.";
			if (e instanceof org.springframework.security.authentication.DisabledException) {
				message = "정지된 계정입니다. 고객센터(2025trippick@gmail.com)로 문의해주세요.";
			}
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", message));
		}
	}

	/**
	 * 아이디 찾기 (이메일로 아이디 조회)
	 */
	@PostMapping("/find-id")
	public ResponseEntity<?> findId(@RequestBody FindIdRequest requestDto) {
		String username = userService.findUsernameByEmail(requestDto.getEmail());
		return ResponseEntity.ok(Map.of("username", username));
	}

	/**
	 * 비밀번호 최종 재설정 (임시 비번 발급)
	 */
	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest requestDto) {
		try {
			userService.resetPassword(requestDto.getUsername(), requestDto.getEmail());
			return ResponseEntity.ok("success");
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	/**
	 * 아이디 찾기용 인증 코드 발송
	 */
	@PostMapping("/find-id/send-code")
	public ResponseEntity<?> sendVerificationCodeForFindId(@RequestBody Map<String, String> request) {
		try {
			String email = request.get("email");
			userService.sendVerificationCodeForFindId(email);
			return ResponseEntity.ok("인증 코드가 이메일로 전송되었습니다.");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	/**
	 * 비밀번호 찾기용 인증 코드 발송
	 */
	@PostMapping("/verify-email/find-pw")
	public ResponseEntity<?> sendVerificationCodeForFindPw(@RequestBody Map<String, String> request) {
		try {
			String username = request.get("username");
			String email = request.get("email");
			userService.sendVerificationCodeForFindPw(username, email);
			return ResponseEntity.ok("인증 코드가 이메일로 전송되었습니다.");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	/**
	 * 일반 인증 코드 발송 (회원가입 등)
	 */
	@PostMapping("/send-verification-code")
	public ResponseEntity<?> sendVerificationCode(@RequestBody Map<String, String> request) {
		try {
			String email = request.get("email");
			userService.sendVerificationCode(email);
			return ResponseEntity.ok("인증 코드가 이메일로 전송되었습니다.");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	/**
	 * 이메일 인증 확인 (공용)
	 */
	@PostMapping("/verify-email")
	public ResponseEntity<?> verifyEmail(@RequestBody EmailVerificationRequest requestDto) {
		boolean isVerified = userService.verifyEmail(requestDto);
		if (isVerified) {
			return ResponseEntity.ok("이메일 인증이 성공적으로 완료되었습니다.");
		} else {
			return ResponseEntity.badRequest().body("인증 코드가 유효하지 않거나 만료되었습니다.");
		}
	}

	/**
	 * 아이디 찾기용 이메일 인증 및 아이디 반환
	 */
	@PostMapping("/find-id/verify")
	public ResponseEntity<?> verifyCodeAndFindId(@RequestBody EmailVerificationRequest requestDto) {
		try {
			String username = userService.verifyCodeAndFindId(requestDto);
			return ResponseEntity.ok(Map.of("username", username));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
}

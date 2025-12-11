package com.trippick.controller;

import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.config.JwtTokenProvider;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.request.EmailVerificationRequest;
import com.trippick.dto.request.FindIdRequest;
import com.trippick.dto.request.ResetPasswordRequest;
import com.trippick.dto.response.JwtAuthenticationResponse;
import com.trippick.service.UserService;

//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {
	private final UserService userService;
	private final AuthenticationManager authenticationManager;
	private final JwtTokenProvider tokenProvider;

	@PostMapping("/signup")
	public ResponseEntity<?> signupUser(@RequestBody UserSignUpDto userSignUpDto) {
		try {
			userService.registerUser(userSignUpDto);
			// 명세서에 따라 생성된 id를 반환할 수 있습니다.
			// Long userId = userService.registerUser(userSignUpDto);
			// return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", userId));
			return ResponseEntity.status(HttpStatus.CREATED).body("회원가입 성공적으로 완료되었습니다.");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> authenticateUser(@RequestBody UserLoginDto loginRequest) {

		// 1. 사용자 아이디와 비밀번호로 Authentication 객체 생성
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

		// 2. 인증 정보를 SecurityContext에 설정
		SecurityContextHolder.getContext().setAuthentication(authentication);

		// 3. 인증 정보를 기반으로 JWT 토큰 생성
		String jwt = tokenProvider.generateToken(authentication);
		// 4. JWT 토큰을 담은 응답 DTO를 반환
		return ResponseEntity.ok(new JwtAuthenticationResponse(jwt));
	}

//	@PostMapping("/logout")
//	public ResponseEntity<?> logoutUser(HttpServletRequest request) {
//		HttpSession session = request.getSession(false);
//		if (session != null) {
//			session.invalidate();
//		}
//		return ResponseEntity.ok("success");
//	}

	@PostMapping("/find-id")
	public ResponseEntity<?> findId(@RequestBody FindIdRequest findIdRequestDto) {
		String username = userService.findUsernameByEmail(findIdRequestDto.getEmail());
		return ResponseEntity.ok(Map.of("username", username));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest resetPasswordDto) {
		userService.resetPassword(resetPasswordDto.getUsername(), resetPasswordDto.getEmail());
		return ResponseEntity.ok("success");
	}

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

	@PostMapping("/verify-email")
	public ResponseEntity<?> verifyEmail(@RequestBody EmailVerificationRequest requestDto) {
		boolean isVerified = userService.verifyEmail(requestDto);
		if (isVerified) {
			return ResponseEntity.ok("이메일 인증이 성공적으로 완료되었습니다.");
		} else {
			return ResponseEntity.badRequest().body("인증 코드가 유효하지 않거나 만료되었습니다.");
		}
	}
}

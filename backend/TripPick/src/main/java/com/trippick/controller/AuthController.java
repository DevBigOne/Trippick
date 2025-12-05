package com.trippick.controller;

import java.util.Map;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.request.EmailVerificationRequestDto;
import com.trippick.dto.request.FindIdRequestDto;
import com.trippick.dto.request.ResetPasswordRequestDto;
import com.trippick.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/auth")
public class AuthController {
	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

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
	public ResponseEntity<?> loginUser(@RequestBody UserLoginDto userLoginDto, HttpServletRequest request) {
		try {
			UserDto loggedInUser = userService.authenticateUser(userLoginDto); // 비밀번호 검증
		
			Authentication authentication = new UsernamePasswordAuthenticationToken(
					loggedInUser, // principal: 인증된 사용자 정보 (UserDto 사용)
					 null,         // credentials: 비밀번호는 저장하지 않음
					 null          // authorities: 권한 목록 (현재는 없음)
			);
			// SecurityContextHolder에 Authentication 객체 설정
			SecurityContext securityContext = SecurityContextHolder.getContext();
			 securityContext.setAuthentication(authentication);

			// 세션 만료 시간 설정
			// Spring Security가 세션을 생성하고 관리하므로, request.getSession(true) 호출은 불필요할 수 있으나, 세션 만료 시간 설정 등을 위해 호출할 수 있습니다.
			HttpSession session = request.getSession(true);
			session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);

			// 사용자 정의 세션 속성에 사용자 정보 저장
			// Spring Security의 getPrincipal()을 통해 얻을 수 있으므로 보통 불필요하지만,프로젝트의 다른 곳에서 이 방식을 사용하고 있을 수 있어 유지
			session.setAttribute("loggedInUser", loggedInUser);
			return ResponseEntity.ok(loggedInUser); // 로그인 성공 시 사용자 정보 반환
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
		}
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logoutUser(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return ResponseEntity.ok("success");
	}

	@PostMapping("/find-id")
	public ResponseEntity<?> findId(@RequestBody FindIdRequestDto findIdRequestDto) {
		String username = userService.findUsernameByEmail(findIdRequestDto.getEmail());
		return ResponseEntity.ok(Map.of("username", username));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequestDto resetPasswordDto) {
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
	public ResponseEntity<?> verifyEmail(@RequestBody EmailVerificationRequestDto requestDto) {
		boolean isVerified = userService.verifyEmail(requestDto);
		if (isVerified) {
			return ResponseEntity.ok("이메일 인증이 성공적으로 완료되었습니다.");
		} else {
			return ResponseEntity.badRequest().body("인증 코드가 유효하지 않거나 만료되었습니다.");
		}
	}
}

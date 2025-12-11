package com.trippick.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserUpdateDto;
import com.trippick.service.UserService;

@RestController
@RequestMapping("api/users")
public class UsersController {

	private final UserService userService;

	public UsersController(UserService userService) {
		this.userService = userService;
	}

	private UserDto getLoggedInUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
			return null;
		}
		String username = authentication.getName();
		return userService.getUserProfileByUsername(username);
	}

	/**
	 * [GET] /api/users/me 내 정보 조회 API (🔒 - JWT 인증 필요)
	 */
	@GetMapping("/me")
	public ResponseEntity<?> getMyProfile() {
		UserDto loggedInUser = getLoggedInUser();
		if (loggedInUser != null) {
			return ResponseEntity.ok(loggedInUser);
		} else {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		}
	}

	/**
	 * [PUT] /api/users/me 내 정보 수정 API (🔒 - JWT 인증 필요)
	 */
	@PutMapping("/me")
	public ResponseEntity<?> updateMyProfile(@RequestBody UserUpdateDto userUpdateDto) {
		UserDto loggedInUser = getLoggedInUser();
		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		}
		userService.updateUserProfile(loggedInUser.getId(), userUpdateDto);
		return ResponseEntity.ok("success");
	}

	/**
	 * [DELETE] /api/users/me 회원 탈퇴 API (🔒 - JWT 인증 필요)
	 */
	@DeleteMapping("/me")
	public ResponseEntity<?> deleteMyAccount() {
		UserDto loggedInUser = getLoggedInUser();
		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		}
		userService.deleteUserAccount(loggedInUser.getId());
		return ResponseEntity.ok("success");
	}

	/**
	 * [GET] /api/users/search 사용자 검색 API (🔒 - JWT 인증 필요)
	 */
	@GetMapping("/search")
	public ResponseEntity<?> searchUsers(@RequestParam String keyword) {
		UserDto loggedInUser = getLoggedInUser();
		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		}
		// TODO: 키워드로 사용자(이메일 또는 닉네임)를 검색하는 로직 구현
		// List<UserSearchResultDto> users = userService.searchUsers(keyword);
		return ResponseEntity.ok("사용자 검색 결과 (구현 예정)");
	}

	/**
	 * [GET] /api/users/me/plans 내 플랜 목록 조회 API (🔒 - JWT 인증 필요)
	 */
	@GetMapping("/me/plans")
	public ResponseEntity<?> getMyPlans(@RequestParam(required = false) String status) {
		UserDto loggedInUser = getLoggedInUser();
		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		}
		// TODO: loggedInUser.getId()와 status를 사용하여 내 플랜 목록을 조회하는 로직 구현
		// List<PlanDto> plans = planService.getPlansByUserId(loggedInUser.getId(),
		// status);
		return ResponseEntity.ok("내 플랜 목록 (구현 예정)");
	}
}

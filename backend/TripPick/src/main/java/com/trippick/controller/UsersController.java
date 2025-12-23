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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserUpdateDto;
import com.trippick.dto.ChangePasswordDto;
import com.trippick.service.UserService;

@RestController
@RequestMapping("api/users")
public class UsersController {

    private final UserService userService;

    public UsersController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 현재 로그인한 사용자 정보 가져오기 (JWT 기반)
     */
    private UserDto getLoggedInUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }

        String username = authentication.getName();
        return userService.getUserProfileByUsername(username);
    }

    /**
     * [GET] /api/users/me - 내 정보 조회 (JWT 인증 필요)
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
     * [PUT] /api/users/me - 내 정보 수정 (JWT 인증 필요)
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
     * [PUT] /api/users/me/password - 내 비밀번호 변경 (JWT 인증 필요)
     */
    @PutMapping("/me/password")
    public ResponseEntity<?> changeMyPassword(@RequestBody ChangePasswordDto changePasswordDto) {
        UserDto loggedInUser = getLoggedInUser();
        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }

        try {
            userService.changeUserPassword(loggedInUser.getId(), changePasswordDto);
            return ResponseEntity.ok("비밀번호가 성공적으로 변경되었습니다.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * [DELETE] /api/users/me - 회원 탈퇴 (JWT 인증 필요)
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
     * [GET] /api/users/search - 사용자 검색 (닉네임 또는 아이디)
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchUser(@RequestParam(required = false) String username, 
                                      @RequestParam(required = false) String nickname) {
        if (nickname != null && !nickname.trim().isEmpty()) {
             java.util.List<UserDto> users = userService.searchUsersByNickname(nickname);
             return ResponseEntity.ok(users);
        } else if (username != null) {
             try {
                UserDto user = userService.getUserProfileByUsername(username);
                return ResponseEntity.ok(java.util.List.of(user));
             } catch (Exception e) {
                return ResponseEntity.ok(java.util.List.of());
             }
        }
        return ResponseEntity.badRequest().body("검색어를 입력하세요.");
    }

}

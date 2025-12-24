package com.trippick.service;

import java.util.List;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.UserUpdateDto;
import com.trippick.dto.request.EmailVerificationRequest;

public interface UserService {

    // 회원가입
    Long registerUser(UserSignUpDto userSignUpDto);

    // 로그인
    UserDto authenticateUser(UserLoginDto userLoginDto);

    // 내 정보 조회 (ID 기준)
    UserDto getUserProfile(Long id);

    // 내 정보 조회 (username 기준)
    UserDto getUserProfileByUsername(String username);

    // 내 정보 수정
    void updateUserProfile(Long id, UserUpdateDto userUpdateDto);

    // 내 비밀번호 변경
    void changeUserPassword(Long id, com.trippick.dto.ChangePasswordDto changePasswordDto);

    // 회원 탈퇴
    void deleteUserAccount(Long id);

    // 아이디 찾기 (username)
    String findUsernameByEmail(String email);

    // 비밀번호 재설정
    void resetPassword(String username, String email);

    // 이메일 인증 코드 전송
    void sendVerificationCode(String email);

     // 아이디 찾기 인증 코드 발송
     void sendVerificationCodeForFindId(String email);
     
     // 비밀번호 찾기 인증 코드 발송
     void sendVerificationCodeForFindPw(String username, String email);

     // 이메일 인증 확인
     boolean verifyEmail(com.trippick.dto.request.EmailVerificationRequest requestDto);

    // 아이디 찾기를 위한 이메일 인증 및 아이디 반환
    String verifyCodeAndFindId(EmailVerificationRequest requestDto);

    // 아이디(username) 사용 가능 여부 확인
    boolean isUsernameAvailable(String username);

    // 닉네임(nickname) 사용 가능 여부 확인
    boolean isNicknameAvailable(String nickname);

    // 닉네임으로 사용자 검색 (초대용)
    List<UserDto> searchUsersByNickname(String nickname);
}

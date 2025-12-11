package com.trippick.service;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.UserUpdateDto;
import com.trippick.dto.request.EmailVerificationRequest;

public interface UserService {

     // 회원가입
     Long registerUser(UserSignUpDto userSignUpDto); // 등록된 유저 ID 반환

     // 로그인
     UserDto authenticateUser(UserLoginDto userLoginDto);

     // 내 정보 조회
     UserDto getUserProfile(Long id);
     
     // 내 정보 조회 (아이디로)
     UserDto getUserProfileByUsername(String username);

     // 내 정보 수정
     void updateUserProfile(Long id, UserUpdateDto userUpdateDto);

     // 회원 탈퇴
     void deleteUserAccount(Long id);
     
     
     // 아이디 찾기 (이메일로)
     String findUsernameByEmail(String email);

     // 비밀번호 재설정 (아이디와 이메일로 사용자 확인 후 임시 비밀번호 발급 또는 비밀번호 변경 링크)
     void resetPassword(String username, String email);

     // 인증 코드 이메일 전송
     void sendVerificationCode(String email);
     
     //이메일 인증 완료 
     boolean verifyEmail(EmailVerificationRequest requestDto);
 }

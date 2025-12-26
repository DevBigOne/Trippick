package com.trippick.mapper;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.model.User;

@Mapper 
public interface UserMapper {
     // 회원가입
     int insertUser(User user) throws SQLException;

     // 아이디로 사용자 조회
     Optional<User> findByUsername(String username) throws SQLException;

     // 이메일로 사용자 조회
     Optional<User> findByEmail(String email) throws SQLException;

     // 닉네임으로 사용자 조회 (정확 일치)
     Optional<User> findByNickname(String nickname) throws SQLException;

     // 닉네임으로 사용자 검색 (부분 일치)
     List<User> searchByNickname(@Param("nickname") String nickname) throws SQLException;

     // ID로 사용자 조회
     Optional<User> findById(Long id) throws SQLException;

     // 사용자 정보 수정
     int updateUser(User user) throws SQLException;

     // 사용자 삭제 -> 회원 탈퇴
     int deleteUser(Long id) throws SQLException;

     // 아이디 찾기 -> 이메일로 아이디 조회
     Optional<String> findUsernameByEmail(String email) throws SQLException;

     // 비밀번호 재설정을 위한 사용자 조회 -> 아이디와 이메일로
     Optional<User> findByUsernameAndEmail(@Param("username") String username, @Param("email") String email) throws SQLException;

     // 비밀번호만 업데이트
     int updatePassword(@Param("id") Long id, @Param("newEncodedPassword") String newEncodedPassword) throws SQLException;
     
     // 이메일 인증 코드 저장
     void saveVerificationCode(String email, String code, LocalDateTime expiresAt) throws SQLException;
     
     // 이메일로 최신 인증 코드 조회
     Optional<String> findLatestCodeByEmail(@Param("email") String email) throws SQLException;
     
     // 사용자 이메일 인증 상태 업데이트
     int updateUserEmailVerified(String email) throws SQLException;
     
     		// --- 관리자 전용 ---
     
     		List<User> findAll(@Param("role") String role, @Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
     
     		int countAll(@Param("role") String role, @Param("keyword") String keyword);
     
     		
     
     		// 통계용
     
     		int countByStatus(@Param("status") String status);
     
     		int countDormant(@Param("dormantDate") java.time.LocalDateTime dormantDate);
     
     		
     
     		void updateStatus(@Param("id") Long id, @Param("status") String status);     void updateRole(@Param("id") Long id, @Param("role") String role);
}
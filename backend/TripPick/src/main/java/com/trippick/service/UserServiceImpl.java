package com.trippick.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collections;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.UserUpdateDto;
import com.trippick.dto.request.EmailVerificationRequest;
import com.trippick.mapper.PlannerMapper;
import com.trippick.mapper.UserMapper;
import com.trippick.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {

	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	private final PlannerMapper plannerMapper;

	@Override
	@Transactional
	public Long registerUser(UserSignUpDto userSignUpDto) {
		try {
			// 1. 아이디 중복 체크
			if (userMapper.findByUsername(userSignUpDto.getUsername()).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
			}

			// 2. 이메일 중복 체크
			if (userMapper.findByEmail(userSignUpDto.getEmail()).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
			}

			// 3. 비밀번호 암호화
			String encodedPassword = passwordEncoder.encode(userSignUpDto.getPassword());

			// 4. User 객체 생성
			User user = new User(null, userSignUpDto.getUsername(), userSignUpDto.getNickname(),
					userSignUpDto.getEmail(), encodedPassword, false, null, "ACTIVE", "ROLE_USER", LocalDateTime.now(),
					LocalDateTime.now(), null);

			// 5. DB 저장
			userMapper.insertUser(user);

			// 6. 인증 코드 생성
			String verificationCode = generateVerificationCode();
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

			// 7. 인증 코드 DB 저장
			userMapper.saveVerificationCode(user.getEmail(), verificationCode, expiresAt);

			// 8. 인증 이메일 발송
			emailService.sendVerificationEmail(user.getEmail(), verificationCode, "[TripPick] 회원가입 이메일 인증 코드입니다.", "TripPick에 가입해주셔서 감사합니다.\n인증 코드: {CODE}\n이 코드를 회원가입 창에 입력해주세요.");

			return user.getId();

		} catch (SQLException e) {
			throw new RuntimeException("회원가입 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public UserDto authenticateUser(UserLoginDto userLoginDto) {
		try {
			User user = userMapper.findByUsername(userLoginDto.getUsername())
					.orElseThrow(() -> new IllegalArgumentException("가입되지 않은 아이디입니다."));

			if (!passwordEncoder.matches(userLoginDto.getPassword(), user.getPassword())) {
				throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
			}

			// 마지막 로그인 시간 업데이트
			user.setLastLoginAt(LocalDateTime.now());
			userMapper.updateUser(user);

			// 통계 정보 조회 (로그인 시에도 필요하다면 추가, 여기선 기본값 0 처리하거나 조회)
			UserDto stats = plannerMapper.selectUserStats(user.getId());

			return UserDto.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
					.nickname(user.getNickname()).profileImage(user.getProfileImage()).role(user.getRole()).createdAt(user.getCreatedAt())
					.planCount(stats != null ? stats.getPlanCount() : 0)
					.totalLikes(stats != null ? stats.getTotalLikes() : 0)
					.totalForks(stats != null ? stats.getTotalForks() : 0)
					.totalTravelDays(stats != null ? stats.getTotalTravelDays() : 0).build();

		} catch (SQLException e) {
			throw new RuntimeException("로그인 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public UserDto getUserProfile(Long id) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

			// 통계 정보 조회
			UserDto stats = plannerMapper.selectUserStats(user.getId());

			return UserDto.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
					.nickname(user.getNickname()).profileImage(user.getProfileImage()).role(user.getRole()).createdAt(user.getCreatedAt())
					.planCount(stats != null ? stats.getPlanCount() : 0)
					.totalLikes(stats != null ? stats.getTotalLikes() : 0)
					.totalForks(stats != null ? stats.getTotalForks() : 0)
					.totalTravelDays(stats != null ? stats.getTotalTravelDays() : 0).build();
		} catch (SQLException e) {
			throw new RuntimeException("사용자 프로필 조회 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public UserDto getUserProfileByUsername(String username) {
		try {
			User user = userMapper.findByUsername(username)
					.orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

			// 통계 정보 조회
			UserDto stats = plannerMapper.selectUserStats(user.getId());

			return UserDto.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
					.nickname(user.getNickname()).profileImage(user.getProfileImage()).role(user.getRole()).createdAt(user.getCreatedAt())
					.planCount(stats != null ? stats.getPlanCount() : 0)
					.totalLikes(stats != null ? stats.getTotalLikes() : 0)
					.totalForks(stats != null ? stats.getTotalForks() : 0)
					.totalTravelDays(stats != null ? stats.getTotalTravelDays() : 0).build();
		} catch (SQLException e) {
			throw new RuntimeException("사용자 프로필 조회 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public void updateUserProfile(Long id, UserUpdateDto userUpdateDto) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

			if (userUpdateDto.getNickname() != null) {
				user.setNickname(userUpdateDto.getNickname());
			}

			if (userUpdateDto.getProfileImage() != null) {
				user.setProfileImage(userUpdateDto.getProfileImage());
			}

			user.setUpdatedAt(LocalDateTime.now());
			userMapper.updateUser(user);

		} catch (SQLException e) {
			throw new RuntimeException("사용자 프로필 수정 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public void changeUserPassword(Long id, com.trippick.dto.ChangePasswordDto changePasswordDto) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

			// 1. 현재 비밀번호 확인
			if (!passwordEncoder.matches(changePasswordDto.getCurrentPassword(), user.getPassword())) {
				throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
			}

			// 2. 새 비밀번호 암호화 및 업데이트
			String encodedNewPassword = passwordEncoder.encode(changePasswordDto.getNewPassword());
			userMapper.updatePassword(id, encodedNewPassword);

		} catch (SQLException e) {
			throw new RuntimeException("비밀번호 변경 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public void deleteUserAccount(Long id) {
		try {
			if (userMapper.findById(id).isEmpty()) {
				throw new IllegalArgumentException("삭제할 사용자를 찾을 수 없습니다.");
			}
			userMapper.deleteUser(id);
		} catch (SQLException e) {
			throw new RuntimeException("회원 탈퇴 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public String findUsernameByEmail(String email) {
		try {
			return userMapper.findUsernameByEmail(email)
					.orElseThrow(() -> new IllegalArgumentException("해당 이메일로 등록된 아이디가 없습니다."));
		} catch (SQLException e) {
			throw new RuntimeException("아이디 조회 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public void resetPassword(String username, String email) {
		try {
			User user = userMapper.findByUsernameAndEmail(username, email)
					.orElseThrow(() -> new IllegalArgumentException("아이디와 이메일이 일치하는 사용자를 찾을 수 없습니다."));

			String temporaryPassword = generateTemporaryPassword();
			String encodedTemporaryPassword = passwordEncoder.encode(temporaryPassword);

			userMapper.updatePassword(user.getId(), encodedTemporaryPassword);
			emailService.sendTemporaryPasswordEmail(user.getEmail(), temporaryPassword);

		} catch (SQLException e) {
			throw new RuntimeException("비밀번호 재설정 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public void sendVerificationCode(String email) {
		try {
			if (userMapper.findByEmail(email).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
			}

			String verificationCode = generateVerificationCode();
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

			userMapper.saveVerificationCode(email, verificationCode, expiresAt);
			emailService.sendVerificationEmail(email, verificationCode, "[TripPick] 회원가입 이메일 인증 코드입니다.", "TripPick에 가입해주셔서 감사합니다.\n인증 코드: {CODE}\n이 코드를 회원가입 창에 입력해주세요.");

		} catch (SQLException e) {
			throw new RuntimeException("인증 코드 전송 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public void sendVerificationCodeForFindId(String email) {
		try {
			// 아이디 찾기에서는 이메일이 DB에 존재해야 함
			userMapper.findByEmail(email)
					.orElseThrow(() -> new IllegalArgumentException("가입되지 않은 이메일입니다."));

			String verificationCode = generateVerificationCode();
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

			userMapper.saveVerificationCode(email, verificationCode, expiresAt);
			emailService.sendVerificationEmail(email, verificationCode, "[TripPick] 아이디 찾기 이메일 인증 코드입니다.", "요청하신 아이디 찾기를 위한 인증 코드입니다.\n인증 코드: {CODE}\n이 코드를 아이디 찾기 창에 입력해주세요.");

		} catch (SQLException e) {
			throw new RuntimeException("인증 코드 전송 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public boolean verifyEmail(EmailVerificationRequest requestDto) {
		try {
			String storedCode = userMapper.findLatestCodeByEmail(requestDto.getEmail()).orElse(null);

			if (storedCode != null && storedCode.equals(requestDto.getCode())) {
				userMapper.updateUserEmailVerified(requestDto.getEmail());
				return true;
			}
			return false;

		} catch (SQLException e) {
			throw new RuntimeException("이메일 인증 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
	public String verifyCodeAndFindId(EmailVerificationRequest requestDto) {
		try {
			String storedCode = userMapper.findLatestCodeByEmail(requestDto.getEmail()).orElse(null);

			// 1. 코드 유효성 검증
			if (storedCode == null || !storedCode.equals(requestDto.getCode())) {
				throw new IllegalArgumentException("인증 코드가 유효하지 않거나 만료되었습니다.");
			}

			// 2. 아이디 찾기
			String username = userMapper.findUsernameByEmail(requestDto.getEmail())
					.orElseThrow(() -> new IllegalArgumentException("코드는 유효하나, 해당 이메일의 아이디를 찾을 수 없습니다."));
			
			// (선택적) 인증 완료 후 코드 삭제 또는 비활성화 로직 추가 가능

			return username;

		} catch (SQLException e) {
			throw new RuntimeException("아이디 찾기 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public boolean isUsernameAvailable(String username) {
		try {
			return userMapper.findByUsername(username).isEmpty();
		} catch (SQLException e) {
			throw new RuntimeException("아이디 중복 확인 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public boolean isNicknameAvailable(String nickname) {
		try {
			return userMapper.findByNickname(nickname).isEmpty();
		} catch (SQLException e) {
			throw new RuntimeException("닉네임 중복 확인 중 데이터베이스 오류 발생", e);
		}
	}

	private String generateVerificationCode() {
		java.util.Random random = new java.util.Random();
		int code = 100000 + random.nextInt(900000);
		return String.valueOf(code);
	}

	private String generateTemporaryPassword() {
		String upperCaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		String lowerCaseChars = "abcdefghijklmnopqrstuvwxyz";
		String numberChars = "0123456789";
		String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";

		String allChars = upperCaseChars + lowerCaseChars + numberChars + specialChars;

		java.security.SecureRandom random = new java.security.SecureRandom();
		java.util.List<Character> passwordChars = new java.util.ArrayList<>();

		passwordChars.add(upperCaseChars.charAt(random.nextInt(upperCaseChars.length())));
		passwordChars.add(lowerCaseChars.charAt(random.nextInt(lowerCaseChars.length())));
		passwordChars.add(numberChars.charAt(random.nextInt(numberChars.length())));
		passwordChars.add(specialChars.charAt(random.nextInt(specialChars.length())));

		for (int i = 0; i < 8; i++) {
			passwordChars.add(allChars.charAt(random.nextInt(allChars.length())));
		}

		java.util.Collections.shuffle(passwordChars);

		StringBuilder password = new StringBuilder();
		for (char ch : passwordChars) {
			password.append(ch);
		}

		return password.toString();
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		try {
			User user = userMapper.findByUsername(username)
					.orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

			return user;

		} catch (SQLException e) {
			throw new RuntimeException("데이터베이스 조회 중 오류 발생", e);
		}
	}

	@Override
	public java.util.List<UserDto> searchUsersByNickname(String nickname) {
		try {
			java.util.List<User> users = userMapper.searchByNickname(nickname);
			return users.stream()
					.map(user -> UserDto.builder().id(user.getId()).username(user.getUsername())
							.nickname(user.getNickname()).email(user.getEmail()).profileImage(user.getProfileImage())
							.build())
					.collect(java.util.stream.Collectors.toList());
		} catch (SQLException e) {
			throw new RuntimeException("사용자 검색 중 데이터베이스 오류 발생", e);
		}
	}
}

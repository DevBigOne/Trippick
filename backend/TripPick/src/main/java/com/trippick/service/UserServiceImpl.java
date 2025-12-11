package com.trippick.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
<<<<<<< HEAD
import java.util.Collections;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
=======

>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.dto.UserDto;
import com.trippick.dto.UserLoginDto;
import com.trippick.dto.UserSignUpDto;
import com.trippick.dto.UserUpdateDto;
<<<<<<< HEAD
import com.trippick.dto.request.EmailVerificationRequest;
=======
import com.trippick.dto.request.EmailVerificationRequestDto;
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
import com.trippick.mapper.UserMapper;
import com.trippick.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
<<<<<<< HEAD
public class UserServiceImpl implements UserService, UserDetailsService {
=======
public class UserServiceImpl implements UserService {
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a

	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;

	@Override
<<<<<<< HEAD
	@Transactional
	public Long registerUser(UserSignUpDto userSignUpDto) {
=======
	@Transactional // 관리하기 위해서 트랙잭션으로 모아서 처리
	public Long registerUser(UserSignUpDto userSignUpDto) {
		// 1. 아이디 중복 체크
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
		try {
			if (userMapper.findByUsername(userSignUpDto.getUsername()).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
			}
<<<<<<< HEAD
=======
			// 2. 이메일 중복 체크
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
			if (userMapper.findByEmail(userSignUpDto.getEmail()).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
			}

<<<<<<< HEAD
			String encodedPassword = passwordEncoder.encode(userSignUpDto.getPassword());

			User user = new User(null,
					userSignUpDto.getUsername(), userSignUpDto.getNickname(), userSignUpDto.getEmail(), encodedPassword,
					false,
					null,
					"ACTIVE",
					LocalDateTime.now(), LocalDateTime.now(), null);

			userMapper.insertUser(user);
			
			String verificationCode = generateVerificationCode();
			
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
			userMapper.saveVerificationCode(user.getEmail(), verificationCode, expiresAt);
			
			emailService.sendVerificationEmail(user.getEmail(), verificationCode);

			return user.getId();
=======
			// 3. 비밀번호 암호화
			String encodedPassword = passwordEncoder.encode(userSignUpDto.getPassword());

			// 4. DTO를 Model로 변환
			User user = new User(null, // ID는 DB에서 자동 생성
					userSignUpDto.getUsername(), userSignUpDto.getNickname(), userSignUpDto.getEmail(), encodedPassword,
					false, // 이메일 미인증 상태로 시작
					null, // 프로필 이미지 초기값 없음
					"ACTIVE", // 초기 상태 ACTIVE
					LocalDateTime.now(), LocalDateTime.now(), null);

			// 5. Mapper를 통해 DB에 저장
			userMapper.insertUser(user);
			
			// 6. 6자리 랜덤 인증 코드 생성
			String verificationCode = generateVerificationCode();
			
			// 7. 인증 코드를 DB에 저장 (유효 시간 10분으로 설정)
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
			userMapper.saveVerificationCode(user.getEmail(), verificationCode, expiresAt);
			
			// 8. 사용자에게 인증 이메일 발송
			emailService.sendVerificationEmail(user.getEmail(), verificationCode);

			return user.getId(); // 저장 후 자동 생성된 ID 반환 (MyBatis 설정에 따라)
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a

		} catch (SQLException e) {
			throw new RuntimeException("회원가입 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public UserDto authenticateUser(UserLoginDto userLoginDto) {
		try {
<<<<<<< HEAD
			User user = userMapper.findByUsername(userLoginDto.getUsername())
					.orElseThrow(() -> new IllegalArgumentException("가입되지 않은 아이디입니다."));

=======
			// 1. 아이디로 사용자 정보 조회
			User user = userMapper.findByUsername(userLoginDto.getUsername())
					.orElseThrow(() -> new IllegalArgumentException("가입되지 않은 아이디입니다."));

			// 2. 입력된 비밀번호와 DB의 암호화된 비밀번호 비교
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
			if (!passwordEncoder.matches(userLoginDto.getPassword(), user.getPassword())) {
				throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
			}

<<<<<<< HEAD
			user.setLastLoginAt(LocalDateTime.now());
			userMapper.updateUser(user);

=======
			// 3. 마지막 로그인 시간 업데이트 (비동기 처리 또는 별도 로직으로 분리 가능)
			user.setLastLoginAt(LocalDateTime.now());
			userMapper.updateUser(user); // 예시: UserMapper에 updateLastLoginTime 같은 메서드 추가 가능

			// 4. Model을 DTO로 변환하여 반환 (비밀번호 제외)
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
			return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getNickname(),
					user.getProfileImage(), user.getCreatedAt());
		} catch (SQLException e) {
			throw new RuntimeException("로그인 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	public UserDto getUserProfile(Long id) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
			return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getNickname(),
					user.getProfileImage(), user.getCreatedAt());
		} catch (SQLException e) {
			throw new RuntimeException("사용자 프로필 조회 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
<<<<<<< HEAD
	public UserDto getUserProfileByUsername(String username) {
		try {
			User user = userMapper.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
			return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getNickname(),
					user.getProfileImage(), user.getCreatedAt());
		} catch (SQLException e) {
			throw new RuntimeException("사용자 프로필 조회 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
=======
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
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

<<<<<<< HEAD
			String temporaryPassword = generateTemporaryPassword();
			String encodedTemporaryPassword = passwordEncoder.encode(temporaryPassword);
			userMapper.updatePassword(user.getId(), encodedTemporaryPassword);
			emailService.sendTemporaryPasswordEmail(user.getEmail(), temporaryPassword);
=======
			// TODO: 실제 비밀번호 재설정 로직 구현
			// 1. 임시 비밀번호 생성
			String temporaryPassword = generateTemporaryPassword();
			// 2. 임시 비밀번호 암호화
			String encodedTemporaryPassword = passwordEncoder.encode(temporaryPassword);
			// 3. DB에 업데이트
			userMapper.updatePassword(user.getId(), encodedTemporaryPassword);
			// 4. 사용자에게 임시 비밀번호 이메일 발송
			 emailService.sendTemporaryPasswordEmail(user.getEmail(), temporaryPassword);
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
			 
		} catch (SQLException e) {
			throw new RuntimeException("비밀번호 재설정 중 데이터베이스 오류 발생", e);
		}
	}
	
	@Override
	@Transactional
	public void sendVerificationCode(String email) {
		try {
<<<<<<< HEAD
=======
			// 1. 이메일 중복 체크
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
			if (userMapper.findByEmail(email).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
			}
			
<<<<<<< HEAD
			String verificationCode = generateVerificationCode();
			
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
			userMapper.saveVerificationCode(email, verificationCode, expiresAt);
			
=======
			// 2. 6자리 랜덤 인증 코드 생성
			String verificationCode = generateVerificationCode();
			
			// 3. 인증 코드를 DB에 저장 (유효 시간 10분으로 설정)
			LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
			userMapper.saveVerificationCode(email, verificationCode, expiresAt);
			
			// 4. 사용자에게 인증 이메일 발송
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
			emailService.sendVerificationEmail(email, verificationCode);

		} catch (SQLException e) {
			throw new RuntimeException("인증 코드 전송 중 데이터베이스 오류 발생", e);
		}
	}

	@Override
	@Transactional
<<<<<<< HEAD
	public boolean verifyEmail(EmailVerificationRequest requestDto) {
=======
	public boolean verifyEmail(EmailVerificationRequestDto requestDto) {
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
		try {
			String storedCode = userMapper.findLatestCodeByEmail(requestDto.getEmail()).orElse(null);

			if (storedCode != null && storedCode.equals(requestDto.getCode())) {
<<<<<<< HEAD
				userMapper.updateUserEmailVerified(requestDto.getEmail());
=======
				// 코드가 일치하면, 해당 이메일을 가진 사용자의 email_verified 상태를 true로 업데이트 처리
				userMapper.updateUserEmailVerified(requestDto.getEmail());
				// TODO: 인증 완료된 코드는 삭제하거나 'verified_at'을 업데이트하는 로직 추가 가능
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
				return true;
			}
			return false;
		} catch (SQLException e) {
			throw new RuntimeException("이메일 인증 중 데이터베이스 오류 발생", e);
		}
	}
	
<<<<<<< HEAD
=======
	// 6자리 랜덤 숫자 코드를 생성하는 private 메서드
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
	private String generateVerificationCode() {
		java.util.Random random = new java.util.Random();
		int code = 100000 + random.nextInt(900000);
		return String.valueOf(code);
	}

	private String generateTemporaryPassword() {
<<<<<<< HEAD
=======
		// 사용할 문자 세트 정의
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
		String upperCaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		String lowerCaseChars = "abcdefghijklmnopqrstuvwxyz";
		String numberChars = "0123456789";
		String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
<<<<<<< HEAD
		String allChars = upperCaseChars + lowerCaseChars + numberChars + specialChars;
		java.security.SecureRandom random = new java.security.SecureRandom();
		java.util.List<Character> passwordChars = new java.util.ArrayList<>();
=======

		// 모든 문자 세트를 결합
		String allChars = upperCaseChars + lowerCaseChars + numberChars + specialChars;

		// 암호학적으로 안전한 난수 생성을 위해 SecureRandom 사용
		java.security.SecureRandom random = new java.security.SecureRandom();

		// 생성할 비밀번호의 길이
		int passwordLength = 10;

		// 비밀번호를 구성할 문자들을 담을 리스트
		java.util.List<Character> passwordChars = new java.util.ArrayList<>();

		// 각 문자 세트에서 최소 1개 이상의 문자를 포함하도록 보장
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
		passwordChars.add(upperCaseChars.charAt(random.nextInt(upperCaseChars.length())));
		passwordChars.add(lowerCaseChars.charAt(random.nextInt(lowerCaseChars.length())));
		passwordChars.add(numberChars.charAt(random.nextInt(numberChars.length())));
		passwordChars.add(specialChars.charAt(random.nextInt(specialChars.length())));
<<<<<<< HEAD
		// Changed the loop to generate a password of a more reasonable length
		for (int i = 0; i < 8; i++) { 
			passwordChars.add(allChars.charAt(random.nextInt(allChars.length())));
		}
		java.util.Collections.shuffle(passwordChars);
=======

		// 나머지 길이만큼 전체 문자 세트에서 랜덤하게 문자를 추가
		for (int i = 0; i < passwordLength - 4; i++) {
			passwordChars.add(allChars.charAt(random.nextInt(allChars.length())));
		}

		// 생성된 문자 리스트를 섞어서 순서를 예측할 수 없게 만듦
		java.util.Collections.shuffle(passwordChars);

		// 문자 리스트를 하나의 문자열로 결합하여 반환
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a
		StringBuilder password = new StringBuilder();
		for (char ch : passwordChars) {
			password.append(ch);
		}
<<<<<<< HEAD
		return password.toString();
	}
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		try {
			com.trippick.model.User user = userMapper.findByUsername(username)
					.orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

			return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(),
					Collections.emptyList());
		} catch (SQLException e) {
			throw new RuntimeException("데이터베이스 조회 중 오류 발생", e);
		}
	}
}
=======

		return password.toString();
	}
}
>>>>>>> b0e005753bd3b72f642d4c8ccab33f41b207ac0a

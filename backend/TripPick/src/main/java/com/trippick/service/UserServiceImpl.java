package com.trippick.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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
import com.trippick.dto.ChangePasswordDto;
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
			if (userMapper.findByUsername(userSignUpDto.getUsername()).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
			}
			if (userMapper.findByEmail(userSignUpDto.getEmail()).isPresent()) {
				throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
			}

			String encodedPassword = passwordEncoder.encode(userSignUpDto.getPassword());
			User user = new User(null, userSignUpDto.getUsername(), userSignUpDto.getNickname(),
					userSignUpDto.getEmail(), encodedPassword, true, null, "ACTIVE", "ROLE_USER", LocalDateTime.now(),
					LocalDateTime.now(), null);

			userMapper.insertUser(user);
			emailService.sendWelcomeEmail(user.getEmail(), user.getNickname());

			return user.getId();
		} catch (SQLException e) {
			throw new RuntimeException("회원가입 오류", e);
		}
	}

	private UserDto convertToDto(User user) {
		UserDto stats = plannerMapper.selectUserStats(user.getId());
		return UserDto.builder()
				.id(user.getId())
				.username(user.getUsername())
				.email(user.getEmail())
				.nickname(user.getNickname())
				.profileImage(user.getProfileImage())
				.role(user.getRole())
				.createdAt(user.getCreatedAt())
				.planCount(stats != null ? stats.getPlanCount() : 0)
				.totalLikes(stats != null ? stats.getTotalLikes() : 0)
				.totalForks(stats != null ? stats.getTotalForks() : 0)
				.totalTravelDays(stats != null ? stats.getTotalTravelDays() : 0)
				.build();
	}

	@Override
	public UserDto authenticateUser(UserLoginDto userLoginDto) {
		try {
			User user = userMapper.findByUsername(userLoginDto.getUsername())
					.orElseThrow(() -> new IllegalArgumentException("가입되지 않은 아이디입니다."));

			if (!passwordEncoder.matches(userLoginDto.getPassword(), user.getPassword())) {
				throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
			}

			user.setLastLoginAt(LocalDateTime.now());
			userMapper.updateUser(user);

			return convertToDto(user);
		} catch (SQLException e) {
			throw new RuntimeException("인증 오류", e);
		}
	}

	@Override
	public UserDto getUserProfile(Long id) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자 없음"));
			return convertToDto(user);
		} catch (SQLException e) {
			throw new RuntimeException("조회 오류", e);
		}
	}

	@Override
	public UserDto getUserProfileByUsername(String username) {
		try {
			User user = userMapper.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("사용자 없음"));
			return convertToDto(user);
		} catch (SQLException e) {
			throw new RuntimeException("조회 오류", e);
		}
	}

	@Override
	@Transactional
	public void updateUserProfile(Long id, UserUpdateDto userUpdateDto) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자 없음"));
			if (userUpdateDto.getNickname() != null) user.setNickname(userUpdateDto.getNickname());
			if (userUpdateDto.getProfileImage() != null) user.setProfileImage(userUpdateDto.getProfileImage());
			user.setUpdatedAt(LocalDateTime.now());
			userMapper.updateUser(user);
		} catch (SQLException e) {
			throw new RuntimeException("수정 오류", e);
		}
	}

	@Override
	@Transactional
	public void changeUserPassword(Long id, ChangePasswordDto changePasswordDto) {
		try {
			User user = userMapper.findById(id).orElseThrow(() -> new IllegalArgumentException("사용자 없음"));
			if (!passwordEncoder.matches(changePasswordDto.getCurrentPassword(), user.getPassword())) {
				throw new IllegalArgumentException("현재 비밀번호 불일치");
			}
			userMapper.updatePassword(id, passwordEncoder.encode(changePasswordDto.getNewPassword()));
		} catch (SQLException e) {
			throw new RuntimeException("비밀번호 변경 오류", e);
		}
	}

	@Override
	@Transactional
	public void deleteUserAccount(Long id) {
		try {
			userMapper.deleteUser(id);
		} catch (SQLException e) {
			throw new RuntimeException("탈퇴 오류", e);
		}
	}

	@Override
	public String findUsernameByEmail(String email) {
		try {
			return userMapper.findUsernameByEmail(email).orElseThrow(() -> new IllegalArgumentException("아이디 없음"));
		} catch (SQLException e) {
			throw new RuntimeException("조회 오류", e);
		}
	}

	@Override
	@Transactional
	public void resetPassword(String username, String email) {
		try {
			User user = userMapper.findByUsernameAndEmail(username, email).orElseThrow(() -> new IllegalArgumentException("일치하는 사용자 정보가 없습니다."));
			String tempPw = generateTemporaryPassword();
			userMapper.updatePassword(user.getId(), passwordEncoder.encode(tempPw));
			emailService.sendTemporaryPasswordEmail(user.getEmail(), tempPw);
		} catch (SQLException e) {
			throw new RuntimeException("초기화 오류", e);
		}
	}

	@Override
	public void sendVerificationCode(String email) {
		try {
			if (userMapper.findByEmail(email).isPresent()) throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
			String code = generateVerificationCode();
			userMapper.saveVerificationCode(email, code, LocalDateTime.now().plusMinutes(3));
			emailService.sendVerificationEmail(email, code, "[TripPick] 이메일 주소 확인을 위한 인증번호 안내", "코드: {CODE}");
		} catch (SQLException e) {
			throw new RuntimeException("전송 오류", e);
		}
	}

	@Override
	public void sendVerificationCodeForFindId(String email) {
		try {
			userMapper.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("가입되지 않은 이메일입니다."));
			String code = generateVerificationCode();
			userMapper.saveVerificationCode(email, code, LocalDateTime.now().plusMinutes(3));
			emailService.sendVerificationEmail(email, code, "[TripPick] 아이디 찾기를 위한 본인확인 인증번호 안내", "코드: {CODE}");
		} catch (SQLException e) {
			throw new RuntimeException("전송 오류", e);
		}
	}

	@Override
	public void sendVerificationCodeForFindPw(String username, String email) {
		try {
			userMapper.findByUsernameAndEmail(username, email).orElseThrow(() -> new IllegalArgumentException("일치하는 회원 정보가 없습니다."));
			String code = generateVerificationCode();
			userMapper.saveVerificationCode(email, code, LocalDateTime.now().plusMinutes(3));
			emailService.sendVerificationEmail(email, code, "[TripPick] 비밀번호 찾기를 위한 본인확인 인증번호 안내", "코드: {CODE}");
		} catch (SQLException e) {
			throw new RuntimeException("전송 오류", e);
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
			throw new RuntimeException("인증 오류", e);
		}
	}

	@Override
	@Transactional
	public String verifyCodeAndFindId(EmailVerificationRequest requestDto) {
		try {
			String storedCode = userMapper.findLatestCodeByEmail(requestDto.getEmail()).orElse(null);
			if (storedCode == null || !storedCode.equals(requestDto.getCode())) throw new IllegalArgumentException("인증번호가 일치하지 않습니다.");
			return userMapper.findUsernameByEmail(requestDto.getEmail()).orElseThrow(() -> new IllegalArgumentException("아이디를 찾을 수 없습니다."));
		} catch (SQLException e) {
			throw new RuntimeException("조회 오류", e);
		}
	}

	@Override
	public boolean isUsernameAvailable(String username) {
		try { return userMapper.findByUsername(username).isEmpty(); } catch (SQLException e) { return false; }
	}

	@Override
	public boolean isNicknameAvailable(String nickname) {
		try { return userMapper.findByNickname(nickname).isEmpty(); } catch (SQLException e) { return false; }
	}

	private String generateVerificationCode() { return String.valueOf(100000 + new java.util.Random().nextInt(900000)); }

	private String generateTemporaryPassword() { return java.util.UUID.randomUUID().toString().substring(0, 8); }

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		try {
			return userMapper.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("사용자 없음: " + username));
		} catch (SQLException e) {
			throw new RuntimeException("DB 조회 오류", e);
		}
	}

	@Override
	public List<UserDto> searchUsersByNickname(String nickname) {
		try {
			return userMapper.searchByNickname(nickname).stream().map(this::convertToDto).collect(Collectors.toList());
		} catch (SQLException e) {
			throw new RuntimeException("검색 오류", e);
		}
	}
}
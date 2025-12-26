package com.trippick.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
	private Long id;
	private String username;
	private String email;
	private String nickname;
	private String profileImage;
	private String role; // 추가
	private LocalDateTime createdAt;
	private int planCount;
	private int totalLikes;
	private int totalForks;
	private int totalTravelDays;
}

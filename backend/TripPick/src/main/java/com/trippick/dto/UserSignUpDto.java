package com.trippick.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSignUpDto { // 회원가입
	
	private String username;
	private String email;
	private String password;
	private String nickname;
}

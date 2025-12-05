package com.trippick.dto.request;

import lombok.Data;

@Data
public class EmailVerificationRequestDto {
	 private String email;
	 private String code;
}

package com.trippick.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "시도 정보 응답 DTO")
public class SidoResponse {
	
	@Schema(description = "시도 코드")
	private int code;
	
	@Schema(description = "시도 이름")
	private String name;
}

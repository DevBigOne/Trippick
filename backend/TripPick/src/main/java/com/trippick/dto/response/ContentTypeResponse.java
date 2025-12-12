package com.trippick.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "관광지 타입 정보 응답 DTO")
public class ContentTypeResponse {
	
	@Schema(description = "콘텐츠 타입 ID")
	private int id;
	
	@Schema(description = "콘텐츠 타입 이름")
	private String name;
}

package com.trippick.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "관광지 정보 응답 DTO")
public class AttractionResponse {
	
	@Schema(description = "관광지 고유 번호 (PK)")
	private Integer no;
	
	@Schema(description = "관광지명")
	private String title;
	
	@Schema(description = "기본 주소")
	private String addr1;
	
	@Schema(description = "원본 이미지 URL")
	private String firstImage1;
	
	@Schema(description = "썸네일 이미지 URL")
	private String firstImage2;
	
	@Schema(description = "관광지 타입 ID")
	private Integer contentTypeId;
	
	@Schema(description = "위도")
	private Double latitude;
	
	@Schema(description = "경도")
	private Double longitude;
}

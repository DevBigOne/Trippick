package com.trippick.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "관광지 검색 요청 DTO")
public class AttractionSearchRequest {

	@Schema(description = "시도 코드 (예: 1=서울, 32=강원)", example = "1")
	private Integer sidoCode;

	@Schema(description = "구군 코드 (예: 1=강남구)", example = "1")
	private Integer gugunCode;

	@Schema(description = "관광지 타입 ID (12:관광지, 14:문화시설, 15:축제, 25:코스, 28:레포츠, 32:숙박, 38:쇼핑, 39:음식점)", example = "12")
	private Integer contentTypeId;

	@Schema(description = "검색 키워드", example = "공원")
	private String keyword;
}

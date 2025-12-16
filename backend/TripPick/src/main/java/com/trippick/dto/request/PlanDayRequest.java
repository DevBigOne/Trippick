package com.trippick.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "여행 일자별 정보 DTO")
public class PlanDayRequest {
	
	@Schema(description = "일차 번호 (1일차, 2일차...)", example = "1")
	private int dayNumber;
	
	@Schema(description = "날짜 (YYYY-MM-DD)", example = "2023-12-25")
	private String date;
	
	@Schema(description = "일차 제목", example = "제주 도착 및 동쪽 탐방")
	private String title;
	
	@Schema(description = "해당 일자의 방문 장소 목록")
	private List<PlanPlaceRequest> places;
}

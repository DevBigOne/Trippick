package com.trippick.dto.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "여행 경로 장소 상세 정보 DTO")
public class PlanPlaceRequest {

	@Schema(description = "관광지 고유 ID (Attraction No)", example = "12345")
	@JsonProperty("contentId")
	private int attractionId;

	@Schema(description = "사용자 메모", example = "점심 식사 예약 필수")
	private String memo;

	@Schema(description = "예상 비용", example = "50000")
	private int cost;

	@Schema(description = "방문 순서 (0부터 시작)", example = "0")
	private int orderIndex;

	@Schema(description = "장소 태그 목록", example = "[\"맛집\", \"커플추천\"]")
	private List<String> tags;

}

package com.trippick.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "여행 계획 생성/수정 요청 DTO")
public class TravelPlanRequest {

	@Schema(description = "여행 계획 ID (신규 생성 시 null)", example = "100")
	private Long id;

	@Schema(description = "작성자 ID (세션 주입)", hidden = true)
	private Long userId;

	@Schema(description = "원본 계획 ID (Fork 시 사용)", hidden = true)
	private Long originalPlanId;

	@Schema(description = "여행 제목", example = "제주도 힐링 여행")
	private String title;

	@Schema(description = "여행 설명", example = "가족과 함께하는 3박 4일")
	private String description;

	@Schema(description = "썸네일 이미지 URL", example = "https://example.com/image.jpg")
	private String thumbnailUrl;

	@Schema(description = "여행 시작일 (YYYY-MM-DD)", example = "2023-12-25")
	private String startDate;

	@Schema(description = "여행 종료일 (YYYY-MM-DD)", example = "2023-12-28")
	private String endDate;

	@Schema(description = "총 예상 비용", example = "1500000")
	private Long totalCost;

	@Schema(description = "태그 목록", example = "[\"제주도\", \"가족여행\"]")
	private List<String> tags;

	@Schema(description = "일자별 세부 계획 목록")
	private List<PlanDayRequest> days;

}

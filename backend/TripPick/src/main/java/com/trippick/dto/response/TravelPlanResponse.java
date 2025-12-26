package com.trippick.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "여행 계획 응답 DTO")
public class TravelPlanResponse {

	@Schema(description = "여행 계획 ID (Primary Key)", example = "1")
	private Long id;

	@Schema(description = "작성자 ID", example = "1")
	private Long userId;

	@Schema(description = "작성자 닉네임", example = "여행러버")
	private String author;

	@Schema(description = "작성자 프로필 이미지", example = "/uploads/profile.jpg")
	private String authorProfileImage;

	@Schema(description = "조회수", example = "100")
	private Integer viewCount;

	@Schema(description = "좋아요 수", example = "10")
	private Integer likeCount;

	@Schema(description = "스크랩(Fork) 수", example = "5")
	private Integer forkCount;

	@Schema(description = "여행 계획 제목", example = "제주도 3박 4일 여행")
	private String title;

	@Schema(description = "여행 계획 설명", example = "가족과 함께하는 힐링 여행")
	private String description;

	@Schema(description = "썸네일 이미지 URL", example = "https://example.com/image.jpg")
	private String thumbnailUrl;

	@Schema(description = "여행 시작 일자", example = "2023-12-25")
	private LocalDate startDate;

	@Schema(description = "여행 종료 일자", example = "2023-12-28")
	private LocalDate endDate;

	@Schema(description = "총 예상 비용", example = "1500000")
	private Long totalCost;

	@Schema(description = "태그 목록", example = "[\"제주도\", \"가족여행\", \"힐링\"]")
	private List<String> tags; // JSON 변환 필요

	@Schema(description = "생성 일시")
	private LocalDateTime createdAt;

	@Schema(description = "수정 일시")
	private LocalDateTime updatedAt;

	@Schema(description = "총 여행 장소 개수 (목록 조회 최적화용)", example = "12")
	private Integer placeCount;

}

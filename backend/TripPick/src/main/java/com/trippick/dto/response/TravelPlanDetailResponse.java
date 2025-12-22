package com.trippick.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "여행 계획 상세 조회 응답 DTO")
public class TravelPlanDetailResponse {

	@Schema(description = "여행 계획 ID", example = "100")
	private Long id;

	@Schema(description = "작성자 ID", example = "1")
	private Long userId;
	
	@Schema(description = "작성자 닉네임", example = "여행러버")
	private String authorName;
	
	@Schema(description = "작성자 프로필 이미지", example = "/uploads/profile.jpg")
	private String authorProfileImage;

	@Schema(description = "여행 제목", example = "제주도 힐링 여행")
	private String title;

	@Schema(description = "여행 설명", example = "가족과 함께하는 3박 4일")
	private String description;

	@Schema(description = "썸네일 이미지 URL", example = "https://example.com/image.jpg")
	private String thumbnailUrl;

	@Schema(description = "여행 시작 일자", example = "2025-12-25")
	private LocalDate startDate;

	@Schema(description = "여행 종료 일자", example = "2025-12-28")
	private LocalDate endDate;

	@Schema(description = "총 예상 비용", example = "1500000")
	private Long totalCost;

	@Schema(description = "태그 목록", example = "[\"제주도\", \"가족여행\"]")
	private List<String> tags;

	@Schema(description = "생성 일시")
	private LocalDateTime createdAt;

	@Schema(description = "수정 일시")
	private LocalDateTime updatedAt;

	@Schema(description = "로그인한 사용자의 좋아요 여부", example = "true")
	@JsonProperty("isLiked")
	private boolean isLiked;

	@Schema(description = "조회수", example = "150")
	private Long viewCount;

	@Schema(description = "좋아요 수", example = "12")
	private Long likeCount;

	@Schema(description = "스크랩(Fork) 수", example = "5")
	private Long forkCount;

	@Schema(description = "일자별 계획 목록")
	private List<PlanDayResponse> days;

	@Getter
	@Setter
	@ToString
	@Schema(description = "여행 일자 상세 정보")
	public static class PlanDayResponse {
		@Schema(description = "일자 ID", example = "10")
		private Long id;

		@Schema(description = "일차 (Day N)", example = "1")
		private int dayNumber;

		@Schema(description = "날짜", example = "2025-12-25")
		private LocalDate date;

		@Schema(description = "일자 제목", example = "Day 1")
		private String title;

		@Schema(description = "방문 장소 목록")
		private List<PlanPlaceResponse> places;
	}

	@Getter
	@Setter
	@ToString
	@Schema(description = "여행 장소 상세 정보")
	public static class PlanPlaceResponse {
		@Schema(description = "장소 ID (PK)", example = "50")
		private Long id;

		@Schema(description = "관광지 고유 ID (ContentId)", example = "126081")
		private Long attractionId;

		@Schema(description = "장소명", example = "성산일출봉")
		private String name;

		@Schema(description = "콘텐츠 타입 ID (12:관광지, 32:숙박, 39:음식점 등)", example = "12")
		private int contentTypeId;

		@Schema(description = "주소", example = "제주 서귀포시 성산읍")
		private String address;

		@Schema(description = "위도", example = "33.458")
		private double latitude;

		@Schema(description = "경도", example = "126.942")
		private double longitude;

		@Schema(description = "장소 이미지 URL", example = "http://...")
		private String firstImage;

		@Schema(description = "메모", example = "일출 보기")
		private String memo;

		@Schema(description = "예상 비용", example = "5000")
		private int cost;

		@Schema(description = "순서 (Order Index)", example = "0")
		private int orderIndex;

		@Schema(description = "장소 태그 목록", example = "[\"맛집\", \"힐링\"]")
		private List<String> tags;
	}
}

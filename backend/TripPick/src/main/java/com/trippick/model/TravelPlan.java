package com.trippick.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "여행 계획 모델 (DB Table: travel_plans)")
public class TravelPlan {

    @Schema(description = "여행 계획 ID (PK)", example = "100")
    private Long id;

    @Schema(description = "작성자 ID (FK)", example = "1")
    private Long userId;

    @Schema(description = "원본 계획 ID (Fork 시)", example = "99")
    private Long originalPlanId;

    @Schema(description = "여행 제목", example = "제주도 힐링 여행")
    private String title;

    @Schema(description = "여행 설명", example = "가족과 함께하는 여행")
    private String description;

    @Schema(description = "썸네일 이미지 URL", example = "https://example.com/image.jpg")
    private String thumbnailUrl;

    @Schema(description = "여행 시작일", example = "2025-12-25")
    private LocalDate startDate;

    @Schema(description = "여행 종료일", example = "2025-12-28")
    private LocalDate endDate;

    @Schema(description = "총 비용", example = "1500000")
    private Long totalCost;

    @Schema(description = "태그 목록 (JSON String)", example = "[\"제주\",\"힐링\"]")
    private String tags;

    @Schema(description = "공개 상태 (PUBLIC, PRIVATE)", example = "PUBLIC")
    private String status;

    @Schema(description = "조회수", example = "0")
    private int viewCount;

    @Schema(description = "좋아요 수", example = "0")
    private int likeCount;

    @Schema(description = "Fork 수", example = "0")
    private int forkCount;

    @Schema(description = "생성 일시")
    private LocalDateTime createdAt;

    @Schema(description = "수정 일시")
    private LocalDateTime updatedAt;
}

package com.trippick.dto.response;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "핫플레이스 및 서비스 통계 응답 DTO")
public class AttractionStatsResponse {
    @Schema(description = "총 생성된 여행 계획 수", example = "1250")
    private long totalPlans;

    @Schema(description = "계획에 등록된 총 여행지 수 (중복 포함)", example = "3400")
    private long totalPlaces;

    @Schema(description = "가장 많이 방문한 광역 지역", example = "제주특별자치도")
    private String topRegion;

    @Schema(description = "마지막 업데이트 시간")
    private LocalDateTime lastUpdated;
}

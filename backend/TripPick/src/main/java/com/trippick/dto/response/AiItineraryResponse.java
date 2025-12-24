package com.trippick.dto.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "AI 여행 계획 생성 응답 DTO")
public class AiItineraryResponse {

    @Schema(description = "생성된 여행 제목", example = "부모님과 함께하는 제주 힐링 여행")
    private String title;

    @Schema(description = "생성된 여행 설명", example = "제주의 자연을 만끽하며 여유롭게 즐기는 2박 3일 코스")
    private String description;

    @Schema(description = "일자별 계획 목록")
    private List<DailyPlan> days;

    @Getter
    @Setter
    @ToString
    @Schema(description = "AI 생성 일정 상세 (일자별)")
    public static class DailyPlan {
        @Schema(description = "일차 (Day N)", example = "1")
        private int dayNumber;

        @Schema(description = "해당 일차의 테마 또는 제목", example = "제주의 푸른 바다 감상")
        private String title;

        @Schema(description = "추천 장소 목록")
        private List<AiPlace> places;
    }

    @Getter
    @Setter
    @ToString
    @Schema(description = "AI 추천 장소 정보")
    public static class AiPlace {
        @Schema(description = "장소명 (AI 생성)", example = "한담해안산책로")
        private String name;

        @Schema(description = "주소 (AI 생성 또는 DB 매핑)", example = "제주특별자치도 제주시 애월읍")
        private String address;

        @Schema(description = "AI 추천 멘트/팁", example = "경사가 완만해서 부모님과 산책하기 좋은 코스입니다.")
        private String memo;

        @Schema(description = "DB 매핑된 장소 ID (매핑 실패 시 null)", example = "12345")
        private Integer contentId;

        @Schema(description = "콘텐츠 타입 ID (관광지:12, 음식점:39 등)", example = "12")
        private Integer contentTypeId;

        @Schema(description = "위도", example = "33.459")
        private Double latitude;

        @Schema(description = "경도", example = "126.311")
        private Double longitude;

        @Schema(description = "대표 이미지 URL", example = "http://example.com/image.jpg")
        private String imageUrl;
    }
}

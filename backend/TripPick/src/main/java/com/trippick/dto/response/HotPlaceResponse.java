package com.trippick.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "인기 여행지 응답 DTO")
public class HotPlaceResponse {
    @Schema(description = "관광지 ID", example = "12345")
    private int attractionId; // 장소 ID

    @Schema(description = "장소명", example = "해운대 해수욕장")
    private String title;

    @Schema(description = "주소", example = "부산광역시 해운대구 해운대해변로 264")
    private String address; // 주소 (addr1)

    @Schema(description = "대표 이미지 URL", example = "http://tong.visitkorea.or.kr/cms/resource/...")
    private String firstImage;

    @Schema(description = "관광지 타입 ID", example = "12")
    private int contentTypeId;

    @Schema(description = "위도", example = "35.158698")
    private double latitude;

    @Schema(description = "경도", example = "129.160384")
    private double longitude;

    @Schema(description = "계획 포함 횟수(인기도)", example = "150")
    private long visitCount;
}

package com.trippick.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Schema(description = "AI 여행 계획 생성 요청 DTO")
public class AiItineraryRequest {

    @Schema(description = "여행지 (도시 또는 지역명)", example = "제주도")
    private String destination;

    @Schema(description = "여행 기간 (일수)", example = "3")
    private int duration;

    @Schema(description = "동행 유형 (예: 부모님, 친구, 연인, 아이)", example = "부모님")
    private String companions;

    @Schema(description = "여행 스타일 태그 목록", example = "[\"힐링\", \"맛집\", \"여유로운\"]")
    private List<String> style;

}

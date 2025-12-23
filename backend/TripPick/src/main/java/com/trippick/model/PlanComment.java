package com.trippick.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "여행 계획 댓글 모델 (DB Table: plan_comments)")
public class PlanComment {

    @Schema(description = "댓글 ID (PK)", example = "1")
    private Long id;

    @Schema(description = "여행 계획 ID (FK)", example = "100")
    private Long planId;

    @Schema(description = "작성자 ID (FK)", example = "1")
    private Long userId;

    @Schema(description = "댓글 내용", example = "정말 좋은 계획이네요!")
    private String content;

    @Schema(description = "부모 댓글 ID (대댓글용)", example = "null")
    private Long parentId;

    @Schema(description = "생성 일시")
    private LocalDateTime createdAt;

    @Schema(description = "수정 일시")
    private LocalDateTime updatedAt;
}

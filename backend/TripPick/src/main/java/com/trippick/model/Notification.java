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
@Schema(description = "통합 알림 모델 (DB Table: notifications)")
public class Notification {

    @Schema(description = "알림 ID (PK)", example = "1")
    private Long id;

    @Schema(description = "수신자 ID (FK)", example = "1")
    private Long receiverId;

    @Schema(description = "송신자 ID (Optional FK)", example = "2")
    private Long senderId;

    @Schema(description = "알림 유형 (INVITE, COMMENT, REPLY, LIKE, KICK)", example = "COMMENT")
    private String type;

    @Schema(description = "알림 메시지", example = "새로운 댓글이 달렸습니다.")
    private String message;

    @Schema(description = "관련 URL (클릭 시 이동)", example = "/plans/100")
    private String relatedUrl;

    @Schema(description = "관련 엔티티 ID (planId 등)", example = "100")
    private Long relatedId;

    @Schema(description = "읽음 여부", example = "false")
    private boolean isRead;

    @Schema(description = "생성 일시")
    private LocalDateTime createdAt;
}

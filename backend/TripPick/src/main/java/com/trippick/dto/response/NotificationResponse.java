package com.trippick.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private Long receiverId;
    private Long senderId;
    private String senderNickname;
    private String senderProfileImage;
    private String type;
    private String message;
    private String relatedUrl;
    private Long relatedId;
    @JsonProperty("isRead")
    private Boolean isRead;
    private LocalDateTime createdAt;
}

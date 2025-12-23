package com.trippick.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanCommentResponse {
    private Long id;
    private Long planId;
    private Long userId;
    private String nickname;
    private String profileImage;
    private String content;
    private Long parentId;
    private int likeCount;
    private boolean isLiked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PlanCommentResponse> replies;
}

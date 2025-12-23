package com.trippick.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notice {
    private Long id;
    private Long userId;        // 작성자(관리자) ID
    private String authorNickname; // 작성자 닉네임 (Join 결과용)
    private String title;
    private String content;
    private String category;    // 안내, 점검, 이벤트, 긴급 등
    private Boolean isPinned;   // 상단 고정 여부
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

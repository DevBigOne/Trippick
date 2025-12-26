package com.trippick.model;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {
    private Long id;
    private Long reporterId;
    private Long reportedUserId;
    private String targetType; // PLAN, COMMENT
    private Long targetId;
    private String reasonCategory;
    private String reasonDetails;
    private LocalDateTime createdAt;
}

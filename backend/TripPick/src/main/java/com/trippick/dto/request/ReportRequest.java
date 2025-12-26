package com.trippick.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportRequest {
    private String targetType; // PLAN, COMMENT
    private Long targetId;
    private String reasonCategory;
    private String reasonDetails;
}

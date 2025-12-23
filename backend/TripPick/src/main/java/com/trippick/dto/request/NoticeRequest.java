package com.trippick.dto.request;

import lombok.Data;

@Data
public class NoticeRequest {
    private String title;
    private String content;
    private String category;
    private Boolean isPinned;
}

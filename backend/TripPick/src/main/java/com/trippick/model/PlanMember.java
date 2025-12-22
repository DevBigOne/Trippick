package com.trippick.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PlanMember {
    private Long id;
    private Long planId;
    private Long userId;
    private String role;   // OWNER, EDITOR, VIEWER
    private String status; // PENDING, ACCEPTED, REJECTED
    private LocalDateTime createdAt;
}

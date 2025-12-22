package com.trippick.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trippick.model.User;
import com.trippick.service.PlanMemberService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Plan Member API", description = "여행 계획 멤버 초대 및 관리 API")
public class PlanMemberController {

    private final PlanMemberService planMemberService;

    @Operation(summary = "계획 멤버 목록 조회", description = "특정 여행 계획에 속한 멤버 목록을 조회합니다.")
    @GetMapping("/plans/{planId}/members")
    public ResponseEntity<List<Map<String, Object>>> getPlanMembers(@PathVariable Long planId) {
        List<Map<String, Object>> members = planMemberService.getPlanMembers(planId);
        return ResponseEntity.ok(members);
    }

    @Operation(summary = "멤버 초대", description = "특정 여행 계획에 다른 사용자를 초대합니다.")
    @PostMapping("/plans/{planId}/invite/{userId}")
    public ResponseEntity<?> inviteMember(@PathVariable Long planId, @PathVariable Long userId, @AuthenticationPrincipal User user) {
        try {
            planMemberService.inviteMember(planId, userId, user.getId());
            return ResponseEntity.ok(Map.of("message", "초대장이 발송되었습니다."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @Operation(summary = "받은 초대 목록 조회", description = "현재 로그인한 사용자에게 온 초대 목록을 조회합니다.")
    @GetMapping("/invitations/me")
    public ResponseEntity<List<Map<String, Object>>> getMyInvitations(@AuthenticationPrincipal User user) {
        List<Map<String, Object>> invitations = planMemberService.getPendingInvitations(user.getId());
        return ResponseEntity.ok(invitations);
    }

    @Operation(summary = "초대 수락/거절", description = "받은 초대에 대해 수락(ACCEPTED) 또는 거절(REJECTED) 응답을 합니다.")
    @PostMapping("/invitations/{memberId}/respond")
    public ResponseEntity<?> respondInvitation(@PathVariable Long memberId, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        try {
            planMemberService.respondToInvitation(memberId, status);
            return ResponseEntity.ok(Map.of("message", "성공적으로 처리되었습니다."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @Operation(summary = "계획 나가기", description = "초대받은 계획에서 스스로 나갑니다.")
    @DeleteMapping("/plans/{planId}/members/me")
    public ResponseEntity<?> leavePlan(@PathVariable Long planId, @AuthenticationPrincipal User user) {
        try {
            planMemberService.leavePlan(planId, user.getId());
            return ResponseEntity.ok(Map.of("message", "계획에서 나갔습니다."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @Operation(summary = "멤버 삭제 (소유자 권한)", description = "계획 소유자가 특정 멤버를 계획에서 삭제합니다.")
    @DeleteMapping("/plans/{planId}/members/{userId}")
    public ResponseEntity<?> removeMember(@PathVariable Long planId, @PathVariable Long userId, @AuthenticationPrincipal User user) {
        try {
            planMemberService.removeMember(planId, user.getId(), userId);
            return ResponseEntity.ok(Map.of("message", "멤버를 성공적으로 삭제했습니다."));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}

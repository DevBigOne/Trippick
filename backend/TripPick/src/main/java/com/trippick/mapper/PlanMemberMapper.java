package com.trippick.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.model.PlanMember;

@Mapper
public interface PlanMemberMapper {
    // 멤버 초대/추가
    void insertMember(PlanMember member);

    // 초대 수락/거절 상태 변경
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    // 이미 멤버(또는 초대 대기 중)인지 확인
    boolean existsByPlanIdAndUserId(@Param("planId") Long planId, @Param("userId") Long userId);

    // 특정 유저의 초대 목록 조회 (플랜 정보 포함)
    List<Map<String, Object>> findPendingInvitationsByUserId(Long userId);
    
    // 특정 플랜의 모든 멤버 상세 정보 조회 (user 테이블과 join)
    List<Map<String, Object>> findMembersByPlanId(Long planId);

    // 플랜 ID와 유저 ID로 멤버 조회 (재초대 로직용)
    PlanMember findByPlanIdAndUserId(@Param("planId") Long planId, @Param("userId") Long userId);

    // 멤버 삭제 (나가기)
    void deleteMember(@Param("planId") Long planId, @Param("userId") Long userId);

    PlanMember findById(Long id);

    // 플랜 기본 정보 조회 (권한 체크용)
    com.trippick.model.TravelPlan findPlanById(Long planId);
}

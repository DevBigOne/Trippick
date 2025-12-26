package com.trippick.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.model.PlanMember;
import com.trippick.model.TravelPlan;

@Mapper
public interface PlanMemberMapper {
    void insertMember(PlanMember member);
    void updateStatus(@Param("id") Long id, @Param("status") String status);
    void deleteMember(@Param("planId") Long planId, @Param("userId") Long userId);
    
    PlanMember findById(Long id);
    PlanMember findByPlanIdAndUserId(@Param("planId") Long planId, @Param("userId") Long userId);
    TravelPlan findPlanById(Long planId);
    
    List<Map<String, Object>> findMembersByPlanId(Long planId);
    List<Map<String, Object>> findPendingInvitationsByUserId(Long userId);
    
    // [추가] 실시간 알림 전송을 위한 전체 멤버 조회
    List<PlanMember> findAllByPlanId(Long planId);
}
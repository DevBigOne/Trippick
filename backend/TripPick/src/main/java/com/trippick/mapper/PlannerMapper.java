package com.trippick.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.dto.UserDto;
import com.trippick.dto.request.PlanDayRequest;
import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.dto.response.TravelPlanResponse;
import com.trippick.dto.response.TravelPlanDetailResponse;

@Mapper
public interface PlannerMapper {

	// 여행 계획 기본 정보 저장 (PK 반환)
	void insertTravelPlan(TravelPlanRequest request);

	// 여행 일자 정보 저장
	void insertPlanDays(@Param("planId") Long planId, @Param("days") List<PlanDayRequest> days);

	// 여행 장소 정보 저장
	void insertPlanPlaces(Map<String, Object> params);

	// 나의 여행 계획 조회
	List<TravelPlanResponse> selectMyTravelPlans(Long userId);

	// 여행 계획 상세 조회
	TravelPlanDetailResponse selectTravelPlanDetail(Long planId);

	// 여행 계획 수정
	void updateTravelPlan(TravelPlanRequest request);
	void deletePlanDays(Long planId);
	void deletePlanPlaces(Long planId);

	// 공개 여행 계획 목록(커뮤니티) 조회
	List<TravelPlanResponse> selectPublicTravelPlans();
	
	// 사용자 통계 조회 메서드 추가
	UserDto selectUserStats(Long userId);

}

package com.trippick.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.trippick.dto.request.PlanDayRequest;
import com.trippick.dto.request.TravelPlanRequest;

@Mapper
public interface PlannerMapper {
	
	// 여행 계획 기본 정보 저장 (PK 반환)
	void insertTravelPlan(TravelPlanRequest request);
	
	// 여행 일자 정보 저장
	void insertPlanDays(@Param("planId") Long planId, @Param("days") List<PlanDayRequest> days);
	
	// 여행 장소 정보 저장
	void insertPlanPlaces(Map<String, Object> params);
	
}

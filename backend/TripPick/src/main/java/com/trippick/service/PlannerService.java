package com.trippick.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.dto.request.PlanDayRequest;
import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.mapper.PlannerMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlannerService {
	
	private final PlannerMapper plannerMapper;
	
	@Transactional
	public void createTravelPlan(TravelPlanRequest request) {
		// 여행 계획 기본 정보 저장
		plannerMapper.insertTravelPlan(request);
		Long planId = request.getId(); // insert 후 keyProperty에 의해 채워진 ID
		
		// 여행 일자 정보 저장
		if (request.getDays() != null && !request.getDays().isEmpty()) {
			plannerMapper.insertPlanDays(planId, request.getDays());
			
			// 각 일자별 장소 정보 저장
			for (PlanDayRequest day : request.getDays()) {
				if (day.getPlaces() != null && !day.getPlaces().isEmpty()) {
					Map<String, Object> params = new HashMap<>();
					params.put("planId", planId);
					params.put("dayNumber", day.getDayNumber());
					params.put("places", day.getPlaces());
					plannerMapper.insertPlanPlaces(params);
				}
			}
		}
	}
}

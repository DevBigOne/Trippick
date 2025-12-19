package com.trippick.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trippick.dto.request.PlanDayRequest;
import com.trippick.dto.request.TravelPlanRequest;
import com.trippick.dto.response.TravelPlanResponse;
import com.trippick.dto.response.TravelPlanDetailResponse;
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
		
		insertDaysAndPlaces(planId, request);
	}

	@Transactional
	public void updateTravelPlan(Long planId, TravelPlanRequest request) {
		request.setId(planId);

		// 메인 정보 수정
		plannerMapper.updateTravelPlan(request);

		// 기존 하위 데이터 삭제
		plannerMapper.deletePlanPlaces(planId);
		plannerMapper.deletePlanDays(planId);

		// 새 하위 데이터 등록
		insertDaysAndPlaces(planId, request);
	}

	// 하위 데이터(일자, 장소) 등록 공통 로직
	private void insertDaysAndPlaces(Long planId, TravelPlanRequest request) {
		if (request.getDays() != null && !request.getDays().isEmpty()) {
			plannerMapper.insertPlanDays(planId, request.getDays());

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

	public List<TravelPlanResponse> getMyTravelPlans(Long userId) {
		return plannerMapper.selectMyTravelPlans(userId);
	}

	/**
	 * 여행 계획 상세 조회
	 *
	 * @param planId 계획 ID
	 * @return 계층 구조화된 상세 정보
	 */
	@Transactional(readOnly = true)
	public TravelPlanDetailResponse getTravelPlanDetail(Long planId) {
		return plannerMapper.selectTravelPlanDetail(planId);
	}

	// 공개 여행 계획 목록(커뮤니티) 조회
	@Transactional(readOnly = true)
	public List<TravelPlanResponse> getPublicTravelPlans(String keyword, String sort) {
		// 현재는 검색/정렬 없이 기본 목록만 반환 (추후 Mapper XML에 동적 쿼리 추가 시 연동)
		return plannerMapper.selectPublicTravelPlans();
	}
}

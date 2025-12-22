# [Guide] 테스트용 더미 데이터 생성기 구현 가이드

## 🎯 목적

추천 시스템(인기 여행 계획, 조회수 정렬 등) 개발 시, 정렬 로직과 UI를 시각적으로 검증하기 위해 **대량의 테스트 데이터**가 필요합니다. 이를 자동화하기 위한 `DataInitializer` 구현 방법을 안내합니다.

## 🛠️ 구현 전략

Spring Boot의 `CommandLineRunner` 인터페이스를 구현하여, 애플리케이션 시작 시점에 자동으로 더미 데이터를 DB에 주입합니다.

### 1. 파일 생성 위치

- **경로**: `backend/TripPick/src/main/java/com/trippick/config/DataInitializer.java`
- **패키지**: `com.trippick.config` (또는 `com.trippick.util`)

### 2. 주요 로직

1.  **사용자 확인**: 더미 데이터를 소유할 임의의 사용자(예: ID 1번)가 있는지 확인합니다.
2.  **반복 생성**: `for` 루프를 사용하여 약 20~30개의 `TravelPlanRequest` 객체를 생성합니다.
3.  **랜덤 데이터**:
    - **제목**: "제주도 여행 1", "부산 힐링 2" 등 번호를 붙여 구분.
    - **썸네일**: 몇 가지 고정된 이미지 URL을 랜덤으로 할당.
    - **통계(중요)**: `view_count`, `like_count`를 `Random` 클래스를 사용해 불규칙하게 부여합니다. (정렬 테스트용)
4.  **저장**: `PlannerService` 또는 `PlannerMapper`를 호출하여 DB에 저장합니다.

### 3. 코드 예시 (Template)

```java
package com.trippick.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import com.trippick.service.PlannerService;
import com.trippick.dto.request.TravelPlanRequest;
// 필요한 import 추가

@Component
@Profile("local") // 로컬 개발 환경에서만 실행되도록 설정 권장
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PlannerService plannerService;

    @Override
    public void run(String... args) throws Exception {
        // 이미 데이터가 많으면 실행 방지 (선택)
        // if (plannerService.count() > 10) return;

        Random random = new Random();
        Long userId = 1L; // 존재하는 사용자 ID

        for (int i = 1; i <= 20; i++) {
            TravelPlanRequest plan = new TravelPlanRequest();
            plan.setUserId(userId);
            plan.setTitle("테스트 여행 계획 " + i);
            plan.setDescription("자동 생성된 더미 데이터입니다.");

            // 날짜, 태그 등 필수 값 설정...

            // 계획 저장
            plannerService.createTravelPlan(plan);

            // 통계 조작 (Mapper 등에 업데이트 메서드가 있다면 활용)
            // plannerMapper.updateStats(plan.getId(), random.nextInt(100), random.nextInt(50));
        }
        System.out.println("✅ 더미 데이터 20개 생성 완료!");
    }
}
```

## ✅ 작업 체크리스트

- [ ] `DataInitializer.java` 파일 생성
- [ ] `createTravelPlan` 호출로 기본 데이터 적재 확인
- [ ] (선택) 통계(`view_count`, `like_count`) 업데이트 로직 추가
- [ ] 서버 재시작 후 메인 페이지/API에서 데이터 확인

# Trip Pick 개발 컨벤션 (Development Convention)

## 1. 개요 (Overview)
본 문서는 **Trip Pick** 프로젝트의 코드 일관성과 유지보수성을 높이기 위한 개발 가이드라인입니다.

---

## 2. Naming Convention

### 2-1. Common
- **Language**: 변수명, 주석 등은 기본적으로 **영어**를 사용하되, 비즈니스 로직 설명 주석은 **한글**을 권장합니다.
- **Casing**:
  - `PascalCase`: Class, Interface, Enum, Vue Component (.vue)
  - `camelCase`: Variable, Method, Parameter
  - `snake_case`: Database Table & Column, URL Path (권장)
  - `kebab-case`: HTML Class, CSS ID/Class, URL Path (대체)
  - `UPPER_SNAKE_CASE`: Constants, Enum Values

### 2-2. Backend (Java/Spring)
- **Class**:
  - Controller: `*Controller` (e.g., `AiItineraryController`)
  - Service: `*Service`, `*ServiceImpl`
  - DTO: `*Request`, `*Response` (e.g., `AiItineraryRequest`)
  - Entity/Model: 명사형 (e.g., `TravelPlan`)
  - Mapper: `*Mapper` (MyBatis)

- **Method**:
  - 조회: `get*`, `find*`, `search*`
  - 생성: `create*`, `add*`, `save*`
  - 수정: `update*`, `modify*`
  - 삭제: `delete*`, `remove*`

### 2-3. Frontend (Vue.js)
- **File**:
  - Component: `PascalCase.vue` (e.g., `PlannerEditor.vue`)
  - Store: `camelCase.ts` (e.g., `userStore.ts`)
  - Composable: `use*` (e.g., `useKakaoMap.ts`)
- **Event**: `emit('kebab-case')` (e.g., `emit('update-plan')`)

---

## 3. Directory Structure

### 3-1. Backend (`backend/TripPick/src/main/java/com/trippick`)
```
├── config/         # 설정 파일 (Security, WebConfig)
├── controller/     # REST Controller (`@RestController`)
├── service/        # Business Logic
├── model/          # Domain Objects (Entity)
├── dto/            # Data Transfer Objects
│   ├── request/
│   └── response/
├── mapper/         # MyBatis Mappers
└── util/           # Utility Classes (JWT, etc.)
```

### 3-2. Frontend (`frontend/trip-pick-front/src`)
```
├── api/            # API Service Modules (Axios)
├── assets/         # Static Files (Images, Fonts)
├── components/     # Reusable Components
│   ├── common/     # Buttons, Modals
│   ├── planner/    # Planner Specific Components (Modal, Editor)
│   └── ...
├── views/          # Page Components (Router Views)
├── stores/         # Pinia Stores
├── router/         # Vue Router Configuration
└── utils/          # Helper Functions
```

---

## 4. Coding Code Style

### 4-1. Backend (Settings)
- **Lombok**: `@Data`, `@Getter`, `@RequiredArgsConstructor` 적극 활용.
- **Logging**: `System.out.println` 지양, `@Slf4j` 사용. `log.info()`, `log.error()`.
- **Response**: `ResponseEntity<?>` 혹은 명시적 DTO 반환.
- **API Path**: `/api/{domain}` (e.g., `/api/plans`, `/api/ai`).

### 4-2. Frontend (Patterns)
- **Composition API**: `<script setup>` 문법 사용.
- **Styling**: **Tailwind CSS** Utility Class 우선 사용.
- **State Management**: **Pinia** 사용.
- **Async**: `async/await` 패턴 사용.

---

## 5. Comment Rules
- **Class/Method Doc**: 주요 로직에 대해 기능, 파라미터, 리턴값을 설명.
- **Inline Comment**: 복잡한 로직이나 비즈니스 규칙 설명 (한글 권장).

```java
/**
 * AI 기반 여행 일정 생성
 * 사용자 입력(Request)을 바탕으로 GMS를 호출하고 결과를 파싱함.
 */
public AiItineraryResponse generateItinerary(AiItineraryRequest request) { ... }
```

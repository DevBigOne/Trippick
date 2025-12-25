# Trip Pick 프로젝트 개요 (Project Overview)

## 1. 프로젝트 소개
**Trip Pick**은 "다른 사람의 여행을 내 것으로(Fork)"라는 컨셉에서 출발한 사용자 참여형 여행 플래너 서비스입니다.
검증된 타인의 여행 코스를 가져와 커스터마이징하거나, **생성형 AI(GMS)**를 통해 1분 만에 나만의 맞춤형 일정을 설계할 수 있습니다.

---

## 2. 핵심 기능 (Key Features)

### 2-1. Planner (여행 계획)
- **Drag & Drop Editor**: 직관적인 UI로 일정 순서를 자유롭게 변경.
- **Smart Fork**: 마음에 드는 타인의 일정을 복제하여 내 보관함에 저장 및 수정.
- **Real-time Collaboration**: WebSocket 기반으로 친구와 실시간 동시 편집 및 마커 동기화(Sync).

### 2-2. AI Itinerary Generator (AI 코스 생성)
- **Generative AI**: 여행지, 기간, 스타일(#힐링, #맛집) 입력 시 최적의 코스 제안.
- **Hybrid Search**: AI가 제안한 텍스트 장소를 DB 실데이터(TourAPI)와 매핑하여 위경도 정보 제공.

### 2-3. Community & Discovery
- **Hot Picks**: 실시간 조회수, 좋아요, Fork 수를 기반으로 인기 여행 계획 큐레이션.
- **Tag Search**: 지역 및 테마 태그(#부산, #액티비티) 기반의 스마트 검색.
- **Review**: 여행 후기 작성 및 공유.

---

## 3. 기술 스택 (Tech Stack)

### Backend
- **Framework**: Spring Boot 3.2
- **Language**: Java 17
- **Database**: MySQL 8.0, MyBatis
- **AI**: Spring AI (OpenAI GMS Integration)
- **Auth**: Spring Security + JWT / Session (Hybrid Support)

### Frontend
- **Framework**: Vue.js 3 (Composition API)
- **State Management**: Pinia
- **Styling**: Tailwind CSS
- **Map**: Kakao Maps API

### Infra & Tools
- **Collaboration**: Git, GitLab, Jira
- **API Doc**: Swagger UI

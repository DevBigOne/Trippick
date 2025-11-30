# ✈️ Trip Pick (트립 픽)
> **"프로처럼 계획하고, 현지인처럼 여행하라"**
> Git의 'Fork' 개념을 도입한 협업 여행 플래너 & 데이터 기반 스마트 추천 서비스

## 1. 프로젝트 소개 (Introduction)
**Trip Pick**은 여행 계획을 공유하고, 타인의 검증된 계획을 **'Fork(복사)'**하여 나만의 일정으로 재가공할 수 있는 플랫폼입니다.
막막한 여행 계획 수립을 돕고, 여행 중 발생하는 변수에는 축적된 데이터를 기반으로 최적의 장소를 추천합니다.

### 🌟 핵심 가치
- **Fork & Customize**: 마음에 드는 여행 계획을 내 보관함으로 가져와 자유롭게 수정
- **Data-Driven Search**: 지역, 예산, 테마 등 상세 조건에 맞는 검증된 플랜 검색
- **Collaboration**: 친구 초대 및 실시간 동시 편집 지원

## 2. 주요 기능 (Key Features)
| 구분 | 기능 | 설명 |
| :--- | :--- | :--- |
| **커뮤니티** | **스마트 검색** | 지역, 예산, 태그(#힐링) 등 상세 필터링 검색 |
| | **플랜 탐색** | Fork 수, 좋아요 수 기반의 인기 플랜 조회 |
| **플래너** | **Plan Fork** | 타인의 플랜을 복사하여 내 일정으로 가져오기 (출처 유지) |
| | **블록 편집** | 장소, 시간, 비용이 포함된 '블록' 단위의 일정 관리 |
| | **실시간 협업** | 동료와 함께 여행 계획 동시 편집 |
| **회원** | **마이페이지** | 나의 플랜 관리, 스크랩 목록, 지난 여행 기록 |

## 3. 기술 스택 (Tech Stack)
### Frontend
- **Framework**: Vue.js 3
- **Language**: TypeScript
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **State Management**: Pinia

### Backend
- **Framework**: Spring Boot (RestAPI)
- **Language**: Java 17+
- **Build Tool**: Maven
- **Database**: MySQL 8.0
- **ORM**: MyBatis
- **Documentation**: Swagger
- **IDE**: STS (Spring Tool Suite)

### AI & Data
- **AI**: Generative AI (LLM) Integration

### Database
- **ERD**: [MySQL Workbench File](DB/TRIP_PICK_Final.mwb)
- **Schema**: [SQL Script](DB/TRIP_PICK_Schema_Final.sql)

## 4. 프로젝트 구조 (Architecture)
(TBD)

## 5. 시작하기 (Getting Started)
(TBD)

## 6. 개발 컨벤션 (Convention)
자세한 내용은 [Trip_Pick_Convention.md](Trip_Pick_Convention.md)를 참고하세요.
- **Commit Message**: `Type: Subject` (예: `Feat: 로그인 기능 구현`)
- **Branch Strategy**: Git-Flow (main, develop, feature/..., fix/...)

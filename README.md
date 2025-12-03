# ✈️ Trip Pick (트립 픽)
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
- **ERD**: [MySQL Workbench File](DB/TRIP_PICK.mwb)
- **Schema**: [SQL Script](DB/TRIP_PICK_Schema.sql)

## 4. 프로젝트 구조 (Architecture)
### 📂 디렉토리 구조
```
EnjoyTrip_Framework/
├── backend/                # 백엔드 소스 코드 (Spring Boot)
│   └── TripPick/           # Trip Pick 백엔드 프로젝트
├── frontend/               # 프론트엔드 소스 코드 (Vue.js)
│   └── trip-pick-front/    # Trip Pick 프론트엔드 프로젝트
├── database/               # 데이터베이스 관련 파일 (Schema, ERD, Data)
├── docs/                   # 프로젝트 문서
│   ├── planning/           # 기획 (SRS, 개요, 아이디어)
│   ├── api/                # API 명세
│   └── guide/              # 개발 가이드, 컨벤션
└── assets/                 # 프로젝트 리소스 (이미지, 디자인)
```

### 📝 주요 문서
- [기획안 (Idea Proposal)](docs/planning/Trip_Pick_Idea_Proposal.md)
- [요구사항 명세서 (SRS)](docs/planning/Trip_Pick_SRS.md)
- [API 명세서 (Session Ver.)](docs/api/Trip_Pick_API_Spec_Session.md)
- [API 요약표 (Session Ver.)](docs/api/Trip_Pick_API_Table_Session.md)
- [API 명세서 (JWT Ver.)](docs/api/Trip_Pick_API_Spec.md)
- [API 요약표 (JWT Ver.)](docs/api/Trip_Pick_API_Table.md)
- [개발 컨벤션](docs/guide/Trip_Pick_Convention.md)
- [Git 브랜치 전략](docs/guide/Git_Branch_Strategy_Guide.md)

## 5. 시작하기 (Getting Started)

### Prerequisites
- Java JDK 17+
- MySQL 8.0
- Maven
- Node.js 18+ (LTS)
- pnpm (`npm install -g pnpm`)

### Backend (Spring Boot)
1. **데이터베이스 설정**
    - MySQL에서 `trip_pick` 스키마 생성
    - `database/schema/TRIP_PICK_Schema.sql` 실행하여 테이블 생성
    - `backend/TripPick/src/main/resources/application.properties`에서 DB 연결 정보 수정

2. **프로젝트 실행**
    ```bash
    cd backend/TripPick
    ./mvnw spring-boot:run
    ```

### Frontend (Vue.js)
1. **의존성 설치**
    ```bash
    cd frontend/trip-pick-front
    pnpm install
    ```

2. **프로젝트 실행**
    ```bash
    pnpm dev
    ```

## 6. 개발 컨벤션 (Convention)
자세한 내용은 [Trip_Pick_Convention.md](docs/guide/Trip_Pick_Convention.md)를 참고하세요.
- **Commit Message**: `type(scope): subject` (예: `feat: 로그인 기능 구현` - **소문자 사용**)
- **Branch Strategy**: Git-Flow (`main`, `develop`, `feature/{part}/{desc}`, `fix/...`)

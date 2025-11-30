# Trip Pick 프로젝트 문서 가이드 (Project Documentation Overview)

본 문서는 **Trip Pick** 프로젝트를 구성하는 주요 문서와 파일들의 역할 및 내용을 요약하여 안내합니다.

---

## 1. 기획 및 설계 (Planning & Design)

### 📄 [Trip_Pick_Idea_Proposal.md](./Trip_Pick_Idea_Proposal.md)
*   **분류**: 아이디어 제안서
*   **역할**: 프로젝트의 **청사진(Blueprint)**
*   **핵심 내용**:
    *   '여행 계획을 Git처럼 Fork하고 관리한다'는 핵심 컨셉 정의
    *   기존 서비스와의 차별화 전략 및 기대 효과
    *   초기 아이디어 구체화 과정 기록

### 📄 [Trip_Pick_SRS.md](./Trip_Pick_SRS.md)
*   **분류**: 요구사항 명세서 (Software Requirements Specification)
*   **역할**: 개발해야 할 **기능 리스트**
*   **핵심 내용**:
    *   기능 요구사항 (회원가입, 플랜 작성, Fork, AI 추천 등)
    *   비기능 요구사항 (성능, 보안, 제약사항)
    *   시스템의 구체적인 동작 방식 정의

---

## 2. 데이터베이스 (Database)

### 💾 [DB/TRIP_PICK_Schema_Final.sql](./DB/TRIP_PICK_Schema_Final.sql)
*   **분류**: DB 스키마 SQL
*   **역할**: 데이터 저장소의 **설계도**
*   **핵심 내용**:
    *   `users` (사용자), `travel_plans` (여행 계획), `attractions` (관광지) 등 테이블 생성 DDL
    *   테이블 간의 관계(Foreign Key) 및 제약 조건 정의
    *   성능 최적화를 위한 인덱스 설정

### 📊 [DB/TRIP_PICK_Final.mwb](./DB/TRIP_PICK_Final.mwb)
*   **분류**: MySQL Workbench 모델 파일
*   **역할**: DB 구조를 시각적으로 보여주는 **ERD 지도**
*   **핵심 내용**:
    *   테이블 간의 관계를 다이어그램 형태로 시각화
    *   MySQL Workbench를 통해 열람 및 편집 가능

---

## 3. API (Backend Interface)

### 📝 [Trip_Pick_API_Spec.md](./Trip_Pick_API_Spec.md)
*   **분류**: API 상세 명세서
*   **역할**: 프론트엔드-백엔드 간의 **상세 계약서**
*   **핵심 내용**:
    *   모든 API의 Endpoint (URL, Method)
    *   요청(Request) 파라미터 및 바디 예시
    *   응답(Response) 데이터 구조 및 JSON 예시
    *   인증(Auth) 방식 및 에러 코드 정의

### 📋 [Trip_Pick_API_Table.md](./Trip_Pick_API_Table.md)
*   **분류**: API 요약표
*   **역할**: 한눈에 보는 **API 치트 시트**
*   **핵심 내용**:
    *   API 목록을 테이블 형태로 간략하게 정리
    *   개발 중 URL이나 파라미터를 빠르게 참조할 때 사용

---

## 4. 개발 규칙 (Rules)

### 📏 [Trip_Pick_Convention.md](./Trip_Pick_Convention.md)
*   **분류**: 개발 컨벤션
*   **역할**: 팀원 간의 **약속 및 규칙**
*   **핵심 내용**:
    *   **Git 전략**: 브랜치 네이밍, 커밋 메시지 규칙
    *   **코딩 스타일**: 변수명(CamelCase/SnakeCase), 들여쓰기 등
    *   **아키텍처**: 디렉토리 구조 및 파일 명명 규칙

---

## 5. 프론트엔드 (Frontend)

### 💻 [FRONT](./FRONT)
*   **분류**: 프론트엔드 소스 디렉토리
*   **역할**: 사용자에게 보여지는 **웹 애플리케이션**
*   **핵심 내용**:
    *   **Tech Stack**: Vue.js 3, TypeScript, Vite, Tailwind CSS
    *   **주요 구성**:
        *   `views/`: 페이지 단위 컴포넌트 (Planner, Community 등)
        *   `components/`: 재사용 가능한 UI 컴포넌트
        *   `stores/`: Pinia 상태 관리

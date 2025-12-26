# Trip Pick API 명세서 (Session Ver.)

> **Version**: 2.0.0 (Final)
> **Auth Method**: HttpSession (JSESSIONID Cookie)

---

## 1. Authentication API (인증)

### 1-1. 회원가입
- **URL**: `POST /api/auth/join`
- **Auth**: Public
- **Description**: 신규 사용자 회원가입.
- **Request Body**:
  ```json
  {
    "userId": "ssafy_user",
    "password": "password123!",
    "name": "김싸피",
    "email": "ssafy@example.com",
    "nickname": "코딩왕",
    "birth": "1995-05-05",
    "gender": "M"
  }
  ```
- **Response**: `200 OK`

### 1-2. 로그인
- **URL**: `POST /api/auth/login`
- **Auth**: Public
- **Description**: 로그인 성공 시 서버에서 `JSESSIONID` 쿠키를 발급합니다.
- **Request Body**:
  ```json
  {
    "userId": "ssafy_user",
    "password": "password123!"
  }
  ```
- **Response**: `200 OK` (Set-Cookie 확인)

### 1-3. 로그아웃
- **URL**: `POST /api/auth/logout`
- **Auth**: User (Session)
- **Description**: 서버 세션을 무효화합니다.
- **Response**: `200 OK`

---

## 2. Planner API (여행 계획)

### 2-1. 여행 계획 생성
- **URL**: `POST /api/plans`
- **Auth**: User
- **Description**: 세션에 저장된 사용자 정보로 여행 계획을 생성합니다.
- **Request Body**: `{ title, description, startDate, endDate, tags, days: [...] }`
- **Response**: `200 OK` (planId 반환)

### 2-2. 여행 계획 상세 조회
- **URL**: `GET /api/plans/{planId}`
- **Auth**: Public/User
- **Description**: 로그인 여부에 따라 `isLiked`, `isWriter` 정보가 달라집니다.

### 2-3. 여행 계획 Fork (가져오기)
- **URL**: `POST /api/plans/{planId}/fork`
- **Auth**: User
- **Description**: **[핵심]** 타인의 플랜을 내 보관함으로 복제합니다.

### 2-4. 여행 계획 좋아요
- **URL**: `POST /api/plans/{planId}/like`
- **Auth**: User

### 2-5. 여행 계획 조회수 증가
- **URL**: `POST /api/plans/{planId}/view`
- **Auth**: Public

### 2-6. 실시간 인기 여행 (Hot Plans)
- **URL**: `GET /api/plans/hot`
- **Auth**: Public
- **Description**: 메인 페이지용 상위 5개 인기 플랜 조회.

---

## 3. AI Itinerary API (AI 코스 생성)

### 3-1. AI 맞춤형 코스 생성
- **URL**: `POST /api/ai/itinerary`
- **Auth**: Public
- **Description**: 생성형 AI 기반 맞춤 코스 추천 (v2.0)
- **Request Body**: `{ destination, duration, companions, style }`
- **Response**: `{ title, days: [ { places: [...] } ] }`

---

## 4. Attraction API (관광지)

### 4-1. 관광지 검색
- **URL**: `GET /api/attractions`
- **Auth**: Public
- **Params**: `sidoCode`, `keyword`, `contentTypeId`

### 4-2. 핫플레이스 (Hot Places)
- **URL**: `GET /api/attractions/hot`
- **Auth**: Public

### 4-3. 서비스 통계
- **URL**: `GET /api/attractions/stats`
- **Auth**: Public

---

## 5. Community API (게시판)
*JWT 버전과 동일하게 동작하지만, 인증 방식만 Session을 사용합니다.*

### 5-1. 게시글 작성
- **URL**: `POST /api/board`
- **Auth**: User

### 5-2. 게시글 목록
- **URL**: `GET /api/board`
- **Auth**: Public

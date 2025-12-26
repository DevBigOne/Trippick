# Trip Pick API 명세서 (JWT Ver.)

> **Version**: 2.0.0 (Final)
> **Base URL**: `http://localhost:8080`
> **Auth Header**: `Authorization: Bearer {Access_Token}`

---

## 1. Authentication API (인증)

### 1-1. 회원가입
- **URL**: `POST /api/auth/join`
- **Auth**: Public
- **Description**: 신규 사용자 회원가입. (이메일 인증 선행 필요 없음, 가입 후 이메일로 인증 코드 발송)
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
- **Description**: ID/PW 검증 후 JWT Access Token 및 Refresh Token 발급.
- **Request Body**:
  ```json
  {
    "userId": "ssafy_user",
    "password": "password123!"
  }
  ```
- **Response**: `200 OK`
  ```json
  {
      "accessToken": "eyJhbGciOiJIUzI1NiIsIn...",
      "refreshToken": "eyJhbGciOiJIUzI1NiIsIn...",
      "role": "ROLE_USER"
  }
  ```

### 1-3. 토큰 재발급
- **URL**: `POST /api/auth/refresh`
- **Auth**: Public (Header에 RefreshToken 포함)
- **Description**: 만료된 AccessToken을 RefreshToken으로 갱신.
- **Response**: `200 OK` (New AccessToken)

### 1-4. 로그아웃
- **URL**: `POST /api/auth/logout`
- **Auth**: User
- **Description**: 서버 측 Refresh Token 삭제.
- **Response**: `200 OK`

---

## 2. Planner API (여행 계획)

### 2-1. 여행 계획 생성
- **URL**: `POST /api/plans`
- **Auth**: User
- **Description**: 새로운 여행 계획을 생성합니다. (초기 생성 or 저장)
- **Request Body**:
  ```json
  {
    "title": "제주도 힐링 여행",
    "description": "친구들과 떠나는 맛집 탐방",
    "startDate": "2024-06-01",
    "endDate": "2024-06-03",
    "totalCost": 500000,
    "tags": ["#맛집", "#힐링", "#제주"],
    "thumbnailUrl": "https://example.com/image.jpg",
    "days": [
        {
            "dayNumber": 1,
            "date": "2024-06-01",
            "title": "Day 1 - 도착 및 점심",
            "places": [
                {
                    "contentId": "123456",
                    "name": "성산일출봉",
                    "contentTypeId": 12,
                    "latitude": 33.458,
                    "longitude": 126.942,
                    "orderIndex": 0
                }
            ]
        }
    ]
  }
  ```
- **Response**: `200 OK`
  ```json
  {
      "status": "success",
      "message": "여행 계획이 저장되었습니다.",
      "planId": 101
  }
  ```

### 2-2. 여행 계획 상세 조회
- **URL**: `GET /api/plans/{planId}`
- **Auth**: Public (비공개 플랜은 403)
- **Description**: 특정 여행 계획의 상세 정보(일정, 장소 포함)를 조회합니다. 로그인 시 `isLiked` 상태 반환.
- **Response**: `200 OK`
  ```json
  {
      "id": 101,
      "title": "제주도 힐링 여행",
      "userId": 5,
      "nickname": "코딩왕",
      "isLiked": true,
      "viewCount": 152,
      "likeCount": 45,
      "forkCount": 12,
      "days": [...]
  }
  ```

### 2-3. 여행 계획 Fork (가져오기)
- **URL**: `POST /api/plans/{planId}/fork`
- **Auth**: User
- **Description**: 타인의 "공개된" 여행 계획을 내 보관함으로 복사합니다. (내용 수정 가능하도록 새 ID 발급)
- **Response**: `200 OK`
  ```json
  {
      "status": "success",
      "message": "여행 계획이 성공적으로 복사되었습니다.",
      "newPlanId": 102
  }
  ```

### 2-4. 여행 계획 좋아요 (Toggle)
- **URL**: `POST /api/plans/{planId}/like`
- **Auth**: User
- **Description**: 좋아요 상태를 토글(ON/OFF)합니다.
- **Response**: `200 OK`

### 2-5. 여행 계획 조회수 증가
- **URL**: `POST /api/plans/{planId}/view`
- **Auth**: Public
- **Description**: 상세 페이지 진입 시 호출하여 조회수를 1 증가시킵니다.
- **Response**: `200 OK`

### 2-6. 실시간 인기 여행 (Hot Plans)
- **URL**: `GET /api/plans/hot`
- **Auth**: Public
- **Description**: 조회수/좋아요/Fork 합산 점수가 높은 상위 5개 플랜을 조회합니다.
- **Response**: `200 OK` (List<TravelPlanResponse>)

---

## 3. AI Itinerary API (AI 코스 생성)

### 3-1. AI 맞춤형 코스 생성
- **URL**: `POST /api/ai/itinerary`
- **Auth**: Public (데모 편의상 Open)
- **Description**: GMS(Generative AI)를 활용하여 사용자 입력 기반 맞춤형 여행 코스를 생성하고, DB 검색(Hybrid Search)을 통해 실존하는 장소 정보를 매핑하여 반환합니다.
- **Request Body**:
  ```json
  {
    "destination": "제주도",
    "duration": 2,  // 2박 3일 (0~2)
    "companions": "친구",
    "style": ["힐링", "맛집", "사진"]
  }
  ```
- **Response**: `200 OK`
  ```json
  {
      "title": "친구와 함께하는 제주도 힐링 여행",
      "description": "제주의 자연을 만끽하며 맛있는 음식을 즐기는 코스입니다.",
      "days": [
          {
              "dayNumber": 1,
              "title": "제주 도착 및 동쪽 감성 여행",
              "places": [
                  {
                      "name": "성산일출봉",
                      "address": "제주 서귀포시 성산읍",
                      "contentId": "12345", // DB 매핑 성공 시 ID 반환
                      "latitude": 33.458,
                      "longitude": 126.942,
                      "description": "일출이 아름다운 세계자연유산"
                  },
                  {
                      "name": "광치기해변",
                      "contentId": null, // 매핑 실패 시 null
                      "description": "성산을 배경으로 사진 찍기 좋은 곳"
                  }
              ]
          }
      ]
  }
  ```

---

## 4. Attraction API (관광지)

### 4-1. 관광지 검색
- **URL**: `GET /api/attractions`
- **Auth**: Public
- **Params**: `sidoCode`, `gugunCode`, `contentTypeId`, `keyword`
- **Description**: 조건에 맞는 관광지 목록을 검색합니다.

### 4-2. 핫플레이스(Hot Places)
- **URL**: `GET /api/attractions/hot`
- **Auth**: Public
- **Description**: 전체 여행 계획에 가장 많이 등록된 상위 10개 장소를 조회합니다.

### 4-3. 서비스 통계
- **URL**: `GET /api/attractions/stats`
- **Auth**: Public
- **Description**: 총 계획 수, 등록 장소 수 등 서비스 전체 통계를 조회합니다.
- **Response**: `200 OK`
  ```json
  {
      "totalPlans": 1250,
      "totalPlaces": 8500,
      "topRegion": "제주도"
  }
  ```

---

## 5. Community API (게시판)

### 5-1. 게시글 작성
- **URL**: `POST /api/board`
- **Auth**: User
- **Request Body**: `title`, `content`, `tags`, `planId`(Optional - 후기 연결)

### 5-2. 게시글 목록 (검색)
- **URL**: `GET /api/board`
- **Params**: `keyword`, `type` (title, content, author), `startDate`, `endDate`

---

## 6. Admin API (관리자)

### 6-1. 회원 목록 조회
- **URL**: `GET /api/admin/users`
- **Auth**: Admin
- **Description**: 전체 회원 목록 조회 및 검색, 강제 탈퇴 기능 제공.

### 6-2. 통계 대시보드
- **URL**: `GET /api/admin/dashboard`
- **Auth**: Admin
- **Description**: 일별 가입자, 트래픽 등 관리자용 차트 데이터 제공.

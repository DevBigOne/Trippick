# Trip Pick API 명세서 (API Specification)

## 1. 개요 (Overview)
본 문서는 **Trip Pick** 프로젝트의 백엔드 API 명세입니다.
모든 API는 **RESTful** 원칙을 따르며, 앞서 정의된 **`TRIP_PICK_Schema_Final.sql`** 및 **`Trip_Pick_Convention.md`**를 준수합니다.

### 1.1 공통 응답 포맷 (Common Response)
모든 응답은 아래 JSON 형식을 따릅니다.

```json
{
  "status": "success",  // success, fail, error
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": { ... }       // 결과 데이터 (없을 경우 null)
}
```

### 1.2 인증 방식 (Authentication)
*   **Authorization Header**: `Bearer {AccessToken}`
*   토큰이 필요한 API는 🔒 표시가 되어 있습니다.

---

## 2. 인증 (Auth)

### 2.1 로그인
*   **URL**: `POST /api/auth/login`
*   **설명**: 사용자 인증 및 JWT 토큰 발급
*   **Request**:
    ```json
    {
      "username": "ssafy",
      "password": "password1234"
    }
    ```
*   **Response**:
    ```json
    {
      "accessToken": "eyJhbG...",
      "refreshToken": "dGhpcy..."
    }
    ```

### 2.2 회원가입
*   **URL**: `POST /api/auth/signup`
*   **설명**: 신규 회원 등록
*   **Request**:
    ```json
    {
      "username": "ssafy",
      "password": "password1234",
      "email": "ssafy@ssafy.com",
      "nickname": "싸피러"
    }
    ```

### 2.3 토큰 갱신
*   **URL**: `POST /api/auth/refresh`
*   **설명**: Refresh Token을 이용한 Access Token 재발급

### 2.4 아이디 찾기
*   **URL**: `POST /api/auth/find-id`
*   **Request**: `{"email": "ssafy@ssafy.com"}`
*   **Response**: `{"username": "ssafy_user"}`

### 2.5 비밀번호 재설정 (임시 비번 발급)
*   **URL**: `POST /api/auth/reset-password`
*   **Request**: `{"username": "ssafy_user", "email": "ssafy@ssafy.com"}`
*   **Response**: `success` (이메일 발송)

### 2.6 로그아웃
*   **URL**: `POST /api/auth/logout`
*   **Response**: `success`

---

## 3. 사용자 (User)

### 3.1 내 정보 조회 🔒
*   **URL**: `GET /api/users/me`
*   **Response**:
    ```json
    {
      "id": 1,
      "username": "ssafy",
      "nickname": "싸피러",
      "email": "ssafy@ssafy.com",
      "profileImage": "https://...",
      "stats": {
        "createdPlans": 12,
        "receivedLikes": 234,
        "receivedForks": 45,
        "totalTravelDays": 67
      }
    }
    ```

### 3.2 내 정보 수정 🔒
*   **URL**: `PUT /api/users/me`
*   **Request**:
    ```json
    {
      "nickname": "새로운닉네임",
      "profileImage": "https://new-image.url",
      "password": "newPassword123"
    }
    ```
*   **Response**: `success`

### 3.3 회원 탈퇴 🔒
*   **URL**: `DELETE /api/users/me`
*   **Response**: `success`

### 3.4 사용자 검색 (초대용) 🔒
*   **URL**: `GET /api/users/search`
*   **Query**: `?keyword=ssafy` (이메일 또는 닉네임)
*   **Response**: `[ { "id": 1, "nickname": "싸피러", "email": "ssafy@..." } ]`

---

## 4. 여행 계획 (Travel Plans)

### 4.1 플랜 목록 조회 (검색 & 필터)
*   **URL**: `GET /api/plans`
*   **Query**:
    *   `keyword`: 검색어 (제목, 태그)
    *   `sidoCode`: 지역 코드
    *   `minDays`, `maxDays`: 여행 기간
    *   `minBudget`, `maxBudget`: 예산 범위
    *   `tags`: 태그 목록 (쉼표 구분)
    *   `sort`: `latest` (최신순), `popular` (인기순), `fork` (Fork순)
*   **Response**:
    ```json
    [
      {
        "id": 10,
        "title": "제주도 힐링 여행",
        "author": { "nickname": "여행왕" },
        "forkCount": 15,
        "likeCount": 30,
        "thumbnail": "https://...",
        "tags": ["제주", "힐링"],
        "budget": 500000,
        "startDate": "2025-08-01",
        "endDate": "2025-08-03"
      }
    ]
    ```

### 4.2 플랜 상세 조회
*   **URL**: `GET /api/plans/{id}`
*   **설명**: 플랜의 상세 정보와 포함된 장소(블록) 목록을 반환
*   **Response**:
    ```json
    {
      "id": 10,
      "title": "제주도 힐링 여행",
      "originalPlanId": 5,  // Fork된 경우 원본 ID
      "places": [
        {
          "id": 101,
          "attractionId": 12345,
          "contentTypeId": 12, // 12:관광지, 39:음식점, 32:숙박 등
          "title": "성산일출봉",
          "dayNumber": 1,
          "orderIndex": 0,
          "memo": "일출 보기",
          "cost": 5000,
          "latitude": 33.458,
          "longitude": 126.942
        }
      ]
    }
    ```

### 4.3 플랜 생성 🔒
*   **URL**: `POST /api/plans`
*   **Request**:
    ```json
    {
      "title": "나만의 여행",
      "startDate": "2025-08-01",
      "endDate": "2025-08-03",
      "tags": ["부산", "맛집"]
    }
    ```

### 4.4 플랜 저장 (전체 수정) 🔒
*   **URL**: `PUT /api/plans/{id}`
*   **설명**: 플랜의 메타데이터와 장소 목록을 한 번에 저장 (Editor 저장 버튼)
*   **Request**:
    ```json
    {
      "title": "수정된 여행 제목",
      "places": [
        {
          "attractionId": 12345,
          "dayNumber": 1,
          "orderIndex": 0,
          "memo": "메모 수정",
          "cost": 10000
        }
      ]
    }
    ```

### 4.5 플랜 Fork (복제) 🔒
*   **URL**: `POST /api/plans/{id}/fork`
*   **설명**: 지정된 플랜을 내 보관함으로 복제 (`original_plan_id` 설정 및 `plan_places` Deep Copy)
*   **Response**: 생성된 새 플랜의 ID

### 4.6 협업자 초대 🔒
*   **URL**: `POST /api/plans/{id}/invite`
*   **Request**:
    ```json
    {
      "targetEmail": "friend@ssafy.com"
    }
    ```
*   **Logic**: `plan_members` 테이블에 `PENDING` 상태로 추가

### 4.7 플랜 좋아요 🔒
*   **URL**: `POST /api/plans/{id}/like`
*   **설명**: 플랜 좋아요 토글 (Toggle)
*   **Response**: `true` (좋아요), `false` (취소)

### 4.8 플랜 북마크 (스크랩) 🔒
*   **URL**: `POST /api/plans/{id}/bookmark`
*   **설명**: 플랜 보관함에 스크랩 토글
*   **Response**: `true` (스크랩), `false` (취소)

### 4.9 댓글 작성 🔒
*   **URL**: `POST /api/plans/{id}/comments`
*   **Request**: `{"content": "좋은 정보 감사합니다!", "parentId": null}`
*   **Response**: `success`

### 4.10 댓글 목록 조회
*   **URL**: `GET /api/plans/{id}/comments`
*   **Response**: `[{id, content, author, createdAt, children: [...]}]`

### 4.11 댓글 삭제 🔒
*   **URL**: `DELETE /api/plans/{id}/comments/{commentId}`
*   **Response**: `success`

---

## 5. 사용자 편의 (User Convenience)

### 5.1 파일 업로드 🔒
*   **URL**: `POST /api/files/upload`
*   **설명**: 여행 대표 이미지 등 파일 업로드 (Multipart/form-data)
*   **Response**: `{"url": "https://s3.bucket.../image.jpg"}`

### 5.2 내 플랜 목록 조회 🔒
*   **URL**: `GET /api/users/me/plans`
*   **Query**: `status` (PUBLIC, PRIVATE, SHARED)
*   **Response**: `[{id, title, status, budget, places, startDate, endDate...}]`

### 5.3 AI 여행 추천 (Advanced) 🔒
*   **URL**: `POST /api/ai/recommend`
*   **Request**: `{"prompt": "제주도 비오는날 갈만한 곳"}`
*   **Response**: 추천 장소 목록 또는 텍스트

### 5.4 전체 통계 조회
*   **URL**: `GET /api/stats`
*   **Response**: `{totalPlans, totalPlaces, topRegion}`

---

## 6. 관광지 (Attractions)

### 6.1 관광지 검색
*   **URL**: `GET /api/attractions`
*   **Query**:
    *   `sidoCode`, `gugunCode`: 지역 필터
    *   `contentTypeId`: 관광지 타입 (12:관광지, 32:숙박, 39:음식점 등)
    *   `keyword`: 검색어
*   **Response**: TourAPI 기반 장소 목록

---

## 7. 핫플레이스 (Hot Places)

### 7.1 핫플레이스 목록
*   **URL**: `GET /api/hot-places`
*   **설명**: 통계 기반 인기 장소 목록 조회

---

## 8. 공지사항 (Notices)

### 8.1 공지사항 목록 조회
*   **URL**: `GET /api/notices`
*   **Query**: `?category={category}&keyword={keyword}`
*   **Response**: `[{id, title, category, isPinned, date, viewCount...}]`

### 8.2 공지사항 상세 조회
*   **URL**: `GET /api/notices/{id}`
*   **Response**: `{id, title, content, category...}`

### 8.3 공지사항 작성 (관리자) 🔒
*   **URL**: `POST /api/notices`
*   **Request**: `{title, content, category, isPinned}`
*   **Response**: `{id}`

---

## 9. 에러 코드 (Error Codes)
| Code | Message | Description |
| :--- | :--- | :--- |
| `400` | `Bad Request` | 잘못된 요청 파라미터 |
| `401` | `Unauthorized` | 인증 실패 (토큰 없음/만료) |
| `403` | `Forbidden` | 권한 없음 (내 플랜이 아님) |
| `404` | `Not Found` | 리소스를 찾을 수 없음 |
| `500` | `Internal Server Error` | 서버 내부 오류 |

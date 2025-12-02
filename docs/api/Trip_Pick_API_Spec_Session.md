# Trip Pick API 명세서 (Session Ver.)

## 1. 개요 (Overview)
본 문서는 **Trip Pick** 프로젝트의 **Session 기반** 백엔드 API 명세입니다.
아직 JWT를 적용하지 않은 단계에서 **HttpSession**을 사용하여 인증을 처리합니다.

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
*   **Method**: **HttpSession** (Cookie: `JSESSIONID`)
*   로그인 성공 시 서버가 자동으로 세션 쿠키를 발급하며, 이후 요청 시 브라우저가 자동으로 쿠키를 포함하여 전송합니다.
*   🔒 표시가 된 API는 **로그인 상태**에서만 호출 가능합니다.

---

## 2. 인증 (Auth)

### 2.1 로그인
*   **URL**: `POST /api/auth/login`
*   **설명**: 사용자 인증 및 세션 생성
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
      "id": 1,
      "username": "ssafy",
      "nickname": "싸피러",
      "email": "ssafy@ssafy.com"
    }
    ```
    *(성공 시 JSESSIONID 쿠키가 Set-Cookie 헤더로 설정됨)*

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

### 2.3 아이디 찾기
*   **URL**: `POST /api/auth/find-id`
*   **Request**: `{"email": "ssafy@ssafy.com"}`
*   **Response**: `{"username": "ssafy_user"}`

### 2.4 비밀번호 재설정 (임시 비번 발급)
*   **URL**: `POST /api/auth/reset-password`
*   **Request**: `{"username": "ssafy_user", "email": "ssafy@ssafy.com"}`
*   **Response**: `success` (이메일 발송)

### 2.5 로그아웃
*   **URL**: `POST /api/auth/logout`
*   **설명**: 세션 무효화 (Invalidate Session)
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
*   **Query**: `keyword`, `sidoCode`, `minDays`, `maxDays`, `minBudget`, `maxBudget`, `tags`, `sort`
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
*   **Response**:
    ```json
    {
      "id": 10,
      "title": "제주도 힐링 여행",
      "originalPlanId": 5,
      "places": [
        {
          "id": 101,
          "attractionId": 12345,
          "contentTypeId": 12,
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
*   **Response**: 생성된 새 플랜의 ID

### 4.6 협업자 초대 🔒
*   **URL**: `POST /api/plans/{id}/invite`
*   **Request**: `{"targetEmail": "friend@ssafy.com"}`

### 4.7 플랜 좋아요 🔒
*   **URL**: `POST /api/plans/{id}/like`
*   **Response**: `true` (좋아요), `false` (취소)

### 4.8 플랜 북마크 (스크랩) 🔒
*   **URL**: `POST /api/plans/{id}/bookmark`
*   **Response**: `true` (스크랩), `false` (취소)

### 4.9 댓글 작성 🔒
*   **URL**: `POST /api/plans/{id}/comments`
*   **Request**: `{"content": "좋은 정보 감사합니다!", "parentId": null}`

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
*   **Response**: `{"url": "https://s3.bucket.../image.jpg"}`

### 5.2 내 플랜 목록 조회 🔒
*   **URL**: `GET /api/users/me/plans`
*   **Query**: `status` (PUBLIC, PRIVATE, SHARED)

### 5.3 AI 여행 추천 (Advanced) 🔒
*   **URL**: `POST /api/ai/recommend`
*   **Request**: `{"prompt": "제주도 비오는날 갈만한 곳"}`

### 5.4 전체 통계 조회
*   **URL**: `GET /api/stats`

---

## 6. 관광지 (Attractions)

### 6.1 관광지 검색
*   **URL**: `GET /api/attractions`
*   **Query**: `sidoCode`, `gugunCode`, `contentTypeId`, `keyword`

---

## 7. 핫플레이스 (Hot Places)

### 7.1 핫플레이스 목록
*   **URL**: `GET /api/hot-places`

---

## 8. 공지사항 (Notices)

### 8.1 공지사항 목록 조회
*   **URL**: `GET /api/notices`

### 8.2 공지사항 상세 조회
*   **URL**: `GET /api/notices/{id}`

### 8.3 공지사항 작성 (관리자) 🔒
*   **URL**: `POST /api/notices`

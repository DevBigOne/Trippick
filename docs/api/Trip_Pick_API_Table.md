# Trip Pick API 요약표 (JWT Ver.)

> **Version**: 2.0.0
> **Last Updated**: 2025.04.18

| 구분 | Method | URI | 인증 | 설명 |
| :--- | :---: | :--- | :---: | :--- |
| **Auth** | POST | `/api/auth/join` | - | 회원가입 (이메일 인증 포함) |
| | POST | `/api/auth/login` | - | 로그인 (JWT 발급) |
| | POST | `/api/auth/refresh` | - | Access Token 재발급 |
| | POST | `/api/auth/logout` | User | 로그아웃 (Refresh Token 삭제) |
| | POST | `/api/auth/email-check` | - | 이메일 중복 체크 |
| **User** | GET | `/api/users/profile` | User | 내 프로필 정보 조회 |
| | PUT | `/api/users/profile` | User | 프로필 수정 (닉네임, 이미지) |
| | PUT | `/api/users/password` | User | 비밀번호 변경 |
| | DELETE | `/api/users` | User | 회원 탈퇴 |
| **Planner** | POST | `/api/plans` | User | 여행 계획 생성 |
| | GET | `/api/plans/{planId}` | - | 여행 계획 상세 조회 |
| | PUT | `/api/plans/{planId}` | User | 여행 계획 수정 |
| | DELETE | `/api/plans/{planId}` | User | 여행 계획 삭제 |
| | GET | `/api/plans/my` | User | 내 여행 계획 목록 조회 |
| | GET | `/api/plans/public` | - | 공개 여행 계획 목록 (커뮤니티) |
| | POST | `/api/plans/{planId}/fork` | User | **Plan Fork (가져오기)** |
| | POST | `/api/plans/{planId}/like` | User | 여행 계획 좋아요 Toggle |
| | POST | `/api/plans/{planId}/view` | - | 여행 계획 조회수 증가 |
| | GET | `/api/plans/hot` | - | **인기 여행 계획 (Hot Picks)** |
| **AI** | POST | `/api/ai/itinerary` | - | **AI 맞춤형 여행 코스 생성 (v2.0)** |
| **Place** | GET | `/api/attractions` | - | 관광지 검색 (지역/타입/키워드) |
| | GET | `/api/attractions/hot` | - | **인기 명소 (Hot Places)** |
| | GET | `/api/attractions/stats` | - | 서비스 실시간 통계 조회 |
| | GET | `/api/attractions/sidos` | - | 시도 코드 목록 |
| | GET | `/api/attractions/{sido}/guguns` | - | 구군 코드 목록 |
| **Board** | GET | `/api/board` | - | 게시글 목록 조회 (검색) |
| | POST | `/api/board` | User | 게시글 작성 |
| | GET | `/api/board/{id}` | - | 게시글 상세 조회 |
| | PUT | `/api/board/{id}` | User | 게시글 수정 |
| | DELETE | `/api/board/{id}` | User | 게시글 삭제 |
| | POST | `/api/board/{id}/comments` | User | 댓글 작성 |
| **Admin** | GET | `/api/admin/users` | Admin | 전체 회원 목록 조회 |
| | PUT | `/api/admin/users/{id}/status` | Admin | 회원 상태 변경 (정지/탈퇴) |
| | GET | `/api/admin/dashboard` | Admin | 관리자 대시보드 통계 |

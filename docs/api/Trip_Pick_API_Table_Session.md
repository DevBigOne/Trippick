# Trip Pick API 요약표 (Session Ver.)

> **Version**: 2.0.0
> **Auth**: HttpSession

| 구분 | Method | URI | 인증 | 설명 |
| :--- | :---: | :--- | :---: | :--- |
| **Auth** | POST | `/api/auth/join` | - | 회원가입 |
| | POST | `/api/auth/login` | - | 로그인 (Session 생성) |
| | POST | `/api/auth/logout` | User | 로그아웃 (Session 무효화) |
| **User** | GET | `/api/users/profile` | User | 프로필 조회 |
| | PUT | `/api/users/profile` | User | 프로필 수정 |
| **Planner** | POST | `/api/plans` | User | 여행 계획 생성 |
| | GET | `/api/plans/{planId}` | - | 상세 조회 |
| | POST | `/api/plans/{planId}/fork` | User | **Plan Fork** |
| | POST | `/api/plans/{planId}/like` | User | 좋아요 |
| | GET | `/api/plans/hot` | - | **Hot Plans** |
| **AI** | POST | `/api/ai/itinerary` | - | **AI 코스 생성** |
| **Place** | GET | `/api/attractions` | - | 관광지 검색 |
| | GET | `/api/attractions/hot` | - | **Hot Places** |
| | GET | `/api/attractions/stats` | - | 통계 조회 |
| **Board** | GET | `/api/board` | - | 게시글 목록 |
| | POST | `/api/board` | User | 게시글 작성 |

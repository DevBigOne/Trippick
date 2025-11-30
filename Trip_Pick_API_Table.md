# Trip Pick API 목록 (Table View)

## 1. 개요 (Overview)
*   **Base URL**: `/api`
*   **Content-Type**: `application/json`
*   **Auth**: `Bearer {AccessToken}` (🔒 표시된 API)

---

## 2. 인증 (Auth)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 로그인 | POST | `/auth/login` | 사용자 인증 및 토큰 발급 | `{username, password}` | `{accessToken, refreshToken}` |
| 회원가입 | POST | `/auth/signup` | 신규 회원 가입 | `{username, email, password...}` | `{id}` |
| 아이디 찾기 | POST | `/auth/find-id` | 이메일로 아이디 찾기 | `{email}` | `{username}` |
| 비번 재설정 | POST | `/auth/reset-password` | 임시 비밀번호 발급 | `{username, email}` | `success` |
| 로그아웃 | POST | `/auth/logout` | 로그아웃 | - | `success` |
| 토큰 갱신 | POST | `/auth/refresh` | Access Token 재발급 | `{refreshToken}` | `{accessToken}` |

## 3. 사용자 (User)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 내 정보 조회 🔒 | GET | `/users/me` | 로그인한 내 정보 조회 | - | `{id, username, nickname...}` |
| 내 정보 수정 🔒 | PUT | `/users/me` | 회원 정보 수정 | `{nickname, profileImage...}` | `success` |
| 회원 탈퇴 🔒 | DELETE | `/users/me` | 회원 탈퇴 | - | `success` |
| 사용자 검색 🔒 | GET | `/users/search` | 초대할 사용자 검색 | `?keyword={email_or_nickname}` | `[{id, nickname, email}]` |
| 내 플랜 조회 🔒 | GET | `/users/me/plans` | 내 플랜 목록 조회 | `?status={PUBLIC|PRIVATE}` | `[{id, title, status...}]` |

## 4. 여행 계획 (Plan)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 플랜 목록 조회 | GET | `/plans` | 플랜 검색 및 필터링 | `?keyword, sidoCode, minDays, maxDays, minBudget, maxBudget, tags, sort` | `[{id, title, author...}]` |
| 플랜 상세 조회 | GET | `/plans/{id}` | 플랜 상세 및 블록 목록 | - | `{id, title, places: [{...}]}` |
| 플랜 생성 🔒 | POST | `/plans` | 새 플랜 생성 | `{title, startDate, tags}` | `{id}` |
| 플랜 저장 🔒 | PUT | `/plans/{id}` | 플랜 수정 (메타+블록) | `{title, places: [{...}]}` | `success` |
| 플랜 Fork 🔒 | POST | `/plans/{id}/fork` | 플랜 복제 (내 보관함으로) | - | `{newPlanId}` |
| 협업자 초대 🔒 | POST | `/plans/{id}/invite` | 멤버 초대 | `{targetEmail}` | `success` |
| 좋아요 🔒 | POST | `/plans/{id}/like` | 좋아요 토글 | - | `true/false` |
| 북마크 🔒 | POST | `/plans/{id}/bookmark` | 북마크 토글 | - | `true/false` |
| 댓글 작성 🔒 | POST | `/plans/{id}/comments` | 댓글 등록 | `{content, parentId}` | `success` |
| 댓글 목록 | GET | `/plans/{id}/comments` | 댓글 조회 | - | `[{id, content, children...}]` |
| 댓글 삭제 🔒 | DELETE | `/plans/{id}/comments/{cid}` | 댓글 삭제 | - | `success` |

## 5. 관광지 (Attractions)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 관광지 검색 | GET | `/attractions` | 관광지 목록 조회 | `?sidoCode, gugunCode, contentTypeId, keyword` | `[{no, title, addr1...}]` |

## 6. 핫플레이스 (Hot Places)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 핫플레이스 목록 | GET | `/hot-places` | 인기 장소 목록 | - | `[{id, name, count...}]` |

## 7. 공지사항 (Notices)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 공지사항 목록 | GET | `/notices` | 공지사항 검색 및 필터 | `?category, keyword` | `[{id, title, isPinned...}]` |
| 공지사항 상세 | GET | `/notices/{id}` | 공지사항 상세 조회 | - | `{id, title, content...}` |
| 공지사항 작성 🔒 | POST | `/notices` | 공지사항 등록 (관리자) | `{title, content, category}` | `{id}` |

## 8. 기타 (Etc)
| 기능명 | Method | URI | 설명 | Request (Body/Query) | Response |
| :--- | :---: | :--- | :--- | :--- | :--- |
| 파일 업로드 🔒 | POST | `/files/upload` | 이미지 업로드 | `MultipartFile` | `{url}` |
| 여행 추천 (AI) 🔒 | POST | `/ai/recommend` | AI 기반 장소 추천 | `{prompt}` | `{recommendations}` |
| 전체 통계 조회 | GET | `/stats` | 전체 통계 (플랜수 등) | - | `{totalPlans, totalPlaces...}` |

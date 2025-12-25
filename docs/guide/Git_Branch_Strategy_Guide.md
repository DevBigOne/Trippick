# 🌿 Git Branch Strategy Guide

## 1. Branch Strategy (Git Flow)

**Trip Pick** 프로젝트는 `Git Flow` 전략을 기반으로 협업을 진행했습니다.

### 1-1. Main Branches
| Branch | Description | Strategy |
| :--- | :--- | :--- |
| **main** | 배포 가능한 최신 안정 버전 | `develop`에서 검증된 코드만 병합 (Tagging) |
| **develop** | 다음 출시 버전을 위한 통합 브랜치 | 모든 Feature 브랜치가 이곳으로 병합됨 |

### 1-2. Feature Branches
새로운 기능 개발 시 `develop`에서 분기하여 사용합니다.

- **Naming Convention**: `feature/{domain}/{feature-name}`
- **Examples**:
  - `feature/common/ai-itinerary` (AI 코스 생성)
  - `feature/be/auth-api` (백엔드 인증)
  - `feature/fe/planner-editor` (프론트엔드 에디터)
  - `feature/common/hompage` (메인 페이지)

### 1-3. Other Branches
- **fix/**: 버그 수정 (e.g., `fix/login-error`)
- **refactor/**: 코드 리팩토링 (e.g., `refactor/planner-logic`)
- **style/**: UI/UX 디자인 수정

---

## 2. Commit Convention

**Angular Commit Message Convention**을 따릅니다.

### 2-1. Format
```
type(scope): subject

body (optional)
```

### 2-2. Types
| Type | Description |
| :--- | :--- |
| **feat** | 새로운 기능 추가 |
| **fix** | 버그 수정 |
| **docs** | 문서 수정 (README 등) |
| **style** | 코드 포맷팅, 세미콜론 누락 등 (로직 변경 없음) |
| **refactor** | 코드 리팩토링 (기능 변경 없음) |
| **test** | 테스트 코드 추가/수정 |
| **chore** | 빌드 태스크, 패키지 매니저 설정 등 |

### 2-3. Examples (Actual Log)
- `feat(be): GMS AI 연동 및 테스트 컨트롤러 구현`
- `feat: 여행 계획 좋아요 및 조회수 기능 구현`
- `refactor: 알람 기능 개선`
- `fix: 글 소유자한테 대댓글 알람 불가로 수정`
- `Merge branch 'feature/common/recommendation' into 'develop'`

---

## 3. Merge Strategy

- **Pull Request (PR)**: 모든 기능 브랜치는 PR을 통해 `develop`으로 병합합니다.
- **Merge Commit**: `Squash Merge` 대신 **일반 Merge**를 사용하여 브랜치 기록과 작업 흐름을 보존합니다.
  - 이유: 기능 단위의 작업 히스토리를 명확히 남기기 위함.

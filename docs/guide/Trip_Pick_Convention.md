# Trip Pick 개발 컨벤션 (Development Convention)

## 1. 개요 (Overview)
본 문서는 **Trip Pick** 프로젝트의 원활한 협업과 코드 품질 유지를 위한 개발 표준을 정의합니다. 모든 팀원은 이 컨벤션을 준수하여 개발을 진행해야 합니다.

---

## 2. Git 협업 전략 (Git Strategy)

### 2.1 브랜치 전략 (Branch Strategy)
**Git-Flow**를 기반으로 하되, 2인 팀 규모에 맞게 간소화하여 운영합니다. 상세 내용은 [Git_Branch_Strategy_Guide.md](Git_Branch_Strategy_Guide.md)를 참고하세요.

*   **`main`**: 배포 가능한 안정적인 버전 (Production)
*   **`develop`**: 개발 중인 버전, 다음 배포를 위한 통합 브랜치
*   **`feature/{part}/{description}`**: 기능 개발 브랜치 (from develop)
    *   `part`: `fe` (Frontend), `be` (Backend), `common` (Common)
    *   예: `feature/fe/login-page`, `feature/be/user-api`
*   **`fix/{part}/{description}`**: 개발 중 발견된 버그 수정 브랜치 (from develop)
    *   예: `fix/be/jwt-error`

### 2.2 커밋 메시지 규칙 (Commit Message)
**[Conventional Commits](https://www.conventionalcommits.org/)** 및 **[Angular Commit Guidelines](https://github.com/angular/angular/blob/main/CONTRIBUTING.md#commit)** 표준을 엄격히 준수합니다. 이모지 사용을 금지하며, 표준 타입만을 사용합니다.

#### 1) 구조 (Structure)
```text
<type>(<scope>): <subject>  <-- 제목 (필수)

<body>                       <-- 본문 (선택)

<footer>                     <-- 꼬리말 (선택)
```

#### 2) 타입 (Type) - 표준 11가지
| Type | 설명 (Description) |
| :--- | :--- |
| **feat** | 새로운 기능 추가 (A new feature) |
| **fix** | 버그 수정 (A bug fix) |
| **docs** | 문서 수정 (Documentation only changes) |
| **style** | 코드 포맷팅, 세미콜론 누락 등 코드 의미에 영향을 주지 않는 변경 (White-space, formatting, etc) |
| **refactor** | 버그 수정이나 기능 추가가 아닌 코드 변경 (A code change that neither fixes a bug nor adds a feature) |
| **perf** | 성능 개선 (A code change that improves performance) |
| **test** | 테스트 코드 추가 및 수정 (Adding missing tests or correcting existing tests) |
| **build** | 빌드 시스템 또는 외부 의존성 변경 (Changes that affect the build system or external dependencies) |
| **ci** | CI 구성 파일 및 스크립트 변경 (Changes to our CI configuration files and scripts) |
| **chore** | 소스 코드나 테스트 파일을 수정하지 않는 기타 변경 (Other changes that don't modify src or test files) |
| **revert** | 이전 커밋 되돌리기 (Reverts a previous commit) |

> **Note**: `design`, `rename`, `remove` 등은 표준 타입이 아닙니다. 상황에 따라 `feat`(UI 변경), `refactor`(파일 이동/삭제), `chore` 등으로 분류하여 작성합니다.

#### 3) 작성 규칙 (Rules)
*   **제목 (Subject)**
    *   **Type**은 반드시 **소문자**로 작성합니다.
    *   **Scope**는 선택 사항이며, 변경된 컴포넌트나 모듈을 명시합니다. (예: `feat(auth): ...`)
    *   **내용**은 한글로 작성하며, **명령문**으로 간결하게 적습니다. (예: `수정함` -> `수정`)
    *   끝에 마침표(.)를 찍지 않습니다.
*   **본문 (Body)**
    *   선택 사항입니다. 제목으로 설명이 부족할 때 **무엇을**, **왜** 변경했는지 상세히 적습니다.
*   **꼬리말 (Footer)**
    *   선택 사항입니다. **BREAKING CHANGE** 또는 관련 이슈 ID(`Closes #123`)를 명시합니다.

#### 4) 예시 (Examples)
*   **기능 추가**: `feat: 로그인 API 구현`
*   **버그 수정**: `fix(search): 검색 필터 오류 수정`
*   **상세 내용 포함**:
    ```text
    feat(auth): JWT 토큰 인증 필터 추가

    - Spring Security 필터 체인에 JwtAuthFilter 등록
    - 만료된 토큰 처리 로직 개선

    Closes #45
    ```

---

## 3. 코딩 컨벤션 (Coding Convention)

### 3.1 공통 (Common)
*   **Encoding**: UTF-8
*   **Indentation**: 2 Spaces (Frontend), 4 Spaces (Backend)
*   **Naming**: 명확하고 의미 있는 영문 이름 사용 (Konglish 지양)

### 3.2 백엔드 (Java / Spring Boot)
*   **Class**: `PascalCase` (예: `UserService`)
*   **Method/Variable**: `camelCase` (예: `findUserById`)
*   **Constant**: `UPPER_SNAKE_CASE` (예: `MAX_LOGIN_RETRY`)
*   **DB Table/Column**: `snake_case` (예: `user_id`, `created_at`)
*   **DTO**: 클래스명 뒤에 `Dto`, `Request`, `Response` 중 하나를 명시 (예: `LoginRequest`, `UserResponse`, `MemberDto`)
    *   `Request`/`Response`가 붙으면 `Dto`는 생략합니다. (예: `LoginRequestDto` (X) -> `LoginRequest` (O))
*   **Lombok**: DTO와 Entity에는 `@Getter`, `@NoArgsConstructor`, `@ToString` 등을 적극 활용하여 보일러플레이트 코드를 줄입니다. (`@Data`는 무분별한 Setter 사용을 막기 위해 지양 권장)

### 3.3 프론트엔드 (Vue.js 3 / TypeScript)
*   **Syntax**: **Composition API**와 `<script setup lang="ts">` 문법을 표준으로 사용합니다.
*   **File Name**:
    *   Vue Component: `PascalCase` (예: `PlanCard.vue`)
    *   TS/JS File: `camelCase` (예: `useAuth.ts`)
*   **Component Name**: Multi-word 권장 (예: `BaseButton` O, `Button` X)
*   **Props**:
    *   Definition: `camelCase`
    *   Template: `kebab-case` (예: `<my-component user-id="1" />`)

---

## 4. API 표준 (API Standards)

### 4.1 URL 네이밍 (RESTful)
*   **소문자** 사용, 단어 구분은 **하이픈(-)** 사용
*   **복수형 명사** 사용 (예: `/users`, `/plans`)
*   **행위(Verb)는 포함하지 않음** (HTTP Method로 표현)

| Method | URL | 설명 |
| :--- | :--- | :--- |
| GET | `/plans` | 플랜 목록 조회 |
| GET | `/plans/{id}` | 플랜 상세 조회 |
| POST | `/plans` | 플랜 생성 |
| PUT | `/plans/{id}` | 플랜 전체 수정 |
| PATCH | `/plans/{id}` | 플랜 일부 수정 |
| DELETE | `/plans/{id}` | 플랜 삭제 |

### 4.2 공통 응답 포맷 (Response Format)
모든 API 응답은 아래의 JSON 구조로 통일합니다.

```json
{
  "status": "success",  // success, fail, error
  "message": "요청이 성공적으로 처리되었습니다.", // 사용자에게 보여줄 메시지 (Optional)
  "data": {             // 실제 데이터 (실패 시 null)
    "id": 1,
    "title": "제주도 여행"
  }
}
```

---

## 5. 디렉토리 구조 (Directory Structure)

### 5.1 Backend (Spring Boot)
```
src/main/java/com/trippick
├── config          // 설정 파일 (Security, Swagger 등)
├── controller      // API 컨트롤러
├── service         // 비즈니스 로직
├── mapper          // MyBatis 매퍼 인터페이스
├── dto             // 데이터 전송 객체
│   ├── request
│   └── response
├── model           // 도메인 모델 (VO/Entity)
└── util            // 유틸리티 클래스
```

### 5.2 Frontend (Vue 3)
```
src
├── assets          // 정적 리소스 (이미지, 폰트)
├── components      // 재사용 가능한 컴포넌트
│   ├── common      // 공통 컴포넌트 (Button, Modal)
│   └── planner     // 플랜 관련 컴포넌트
├── views           // 페이지 단위 컴포넌트
├── stores          // Pinia 상태 관리
├── router          // 라우터 설정
├── api             // API 호출 함수 모음
└── types           // TypeScript 타입 정의
```

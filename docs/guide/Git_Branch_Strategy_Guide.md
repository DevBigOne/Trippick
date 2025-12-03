# Git Branch Strategy Guide (2인 팀 협업 가이드)

## 1. 개요 (Overview)
본 문서는 **Trip Pick** 프로젝트(2인 팀)를 위한 Git 브랜치 전략 및 협업 가이드라인입니다.
**Git-Flow**를 기반으로 하되, 소규모 팀의 민첩성을 위해 절차를 간소화하여 운영합니다.

---

## 2. 브랜치 종류 (Branch Types)

### 1) `main` (Production)
*   **역할**: 언제든지 배포 가능한 **안정적인 상태**를 유지하는 브랜치입니다.
*   **규칙**:
    *   직접 `push` 금지 (반드시 Merge Request를 통해서만 병합)
    *   모든 기능 개발과 테스트가 완료된 `develop` 브랜치만 병합됩니다.

### 2) `develop` (Integration)
*   **역할**: 개발 중인 코드가 모이는 **통합 브랜치**입니다.
*   **규칙**:
    *   팀원들의 기능 개발(`feature`) 브랜치가 이곳으로 병합됩니다.
    *   이곳에서 통합 테스트를 진행하며, 문제가 없을 경우 `main`으로 병합합니다.

### 3) `feature/...` (Feature Development)
*   **역할**: 새로운 기능을 개발하는 브랜치입니다.
*   **생성 위치**: `develop` 브랜치에서 생성
*   **명명 규칙**: `feature/{part}/{description}`
    *   `part`: `fe` (프론트엔드), `be` (백엔드), `common` (공통)
    *   `description`: 기능 요약 (영문 소문자, 하이픈 권장)
    *   **예시**:
        *   `feature/fe/login-page` (프론트엔드 로그인 페이지)
        *   `feature/be/user-api` (백엔드 사용자 API)

### 4) `fix/...` (Bug Fix)
*   **역할**: 개발 중(`develop`) 발견된 버그를 수정하는 브랜치입니다.
*   **생성 위치**: `develop` 브랜치에서 생성
*   **예시**: `fix/be/jwt-error`

---

## 3. 작업 워크플로우 (Workflow)

### Step 1. 이슈 등록 (GitLab Issue)
작업 시작 전, GitLab Issue에 할 일을 등록합니다. (선택 사항이지만 권장)

### Step 2. 브랜치 생성 (Local)
`develop` 브랜치에서 최신 코드를 받아온 후, 작업 브랜치를 생성합니다.

```bash
# 1. develop 브랜치로 이동 및 최신화
git checkout develop
git pull origin develop

# 2. 기능 브랜치 생성 (예: 로그인 기능)
git checkout -b feature/fe/login-page
```

### Step 3. 개발 및 커밋 (Commit)
작업을 진행하고 커밋합니다. **커밋 메시지 컨벤션**을 준수해주세요.

```bash
git add .
git commit -m "feat(auth): 로그인 페이지 UI 구현"
```

### Step 4. 원격 저장소 푸시 (Push)
작업한 브랜치를 원격 저장소(GitLab)에 올립니다.

```bash
git push origin feature/fe/login-page
```

### Step 5. Merge Request (MR) 생성
GitLab 웹에서 `feature/fe/login-page` → `develop` 브랜치로 **Merge Request**를 생성합니다.
*   **Title**: `feat: 로그인 페이지 구현`
*   **Description**: 작업 내용 요약, 스크린샷 등
*   **Assignee**: 본인
*   **Reviewer**: 동료 팀원

### Step 6. 코드 리뷰 및 병합 (Review & Merge)
1.  동료가 코드를 리뷰하고 승인(Approve)합니다.
2.  이상이 없으면 `Merge` 버튼을 눌러 `develop`에 병합합니다.
3.  병합 후 `feature` 브랜치는 삭제합니다.

### Step 7. 로컬 동기화
다시 로컬로 돌아와 `develop`을 최신화하고 다음 작업을 준비합니다.

```bash
git checkout develop
git pull origin develop
git branch -d feature/fe/login-page  # 다 쓴 브랜치 삭제
```

---

## 4. 충돌 해결 (Conflict Resolution)
Merge 시 충돌이 발생하면, 로컬에서 해결 후 다시 Push 합니다.

1.  `git checkout develop` -> `git pull origin develop`
2.  `git checkout feature/...` (내 작업 브랜치)
3.  `git merge develop` (최신 develop 내용을 내 브랜치로 가져옴)
4.  충돌 파일 수정 후 `git add`, `git commit`
5.  `git push`

---

## 5. 요약 (Summary)
1.  항상 **`develop`**에서 시작 (`git pull` 필수)
2.  **`feature/...`** 브랜치 따서 작업
3.  작업 후 **Push** & **Merge Request**
4.  동료 리뷰 후 **Merge**

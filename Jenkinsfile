// Mattermost 알림 함수
def sendMMNotify(boolean success, Map info) {
    try {
        def action = info.action ?: "Build"
        def status = success ? "성공 ✅" : "실패 ❌"
        def emoji = success ? ":jenkins7:" : ":angry_jenkins:"
        def titleLine = "### ${action} ${status}"

        // 정보 테이블
        def rows = []
        if (info.branch) rows << "| 브랜치 | `${info.branch}` |"
        if (info.commit) rows << "| 커밋 | ${info.commit} |"

        // 빌드 번호 + 소요시간 한 줄 결합
        def buildInfo = "#${env.BUILD_NUMBER}"
        if (info.duration) buildInfo += " · ${info.duration}"
        rows << "| 빌드 | ${buildInfo} |"

        // 실패 시 실패 Stage 표시
        if (!success) {
            def failedStage = env.STAGE_NAME ?: "unknown"
            rows << "| 실패 Stage | ${failedStage} |"
        }

        def table = "| 항목 | 내용 |\n|------|------|\n" + rows.join("\n")

        // 하단 멘션 + 빌드 링크
        def footer = ""
        if (info.mention) footer += "${info.mention}"
        if (info.buildUrl) footer += " · [빌드 보기](${info.buildUrl})"

        def text = "${titleLine}\n\n${table}\n\n${footer}"

        // 실패 시 에러 로그 첨부
        if (!success && info.details) {
            text += "\n\n**에러 로그:**\n```\n${info.details}\n```"
        }

        writeFile file: 'payload.json', text: groovy.json.JsonOutput.toJson([
            text      : text,
            username  : "Jenkins",
            icon_emoji: emoji
        ])

        withCredentials([string(credentialsId: 'mattermost-webhook', variable: 'MM_WEBHOOK')]) {
            sh '''
              set +x
              curl -sS -H 'Content-Type: application/json' \
                --data-binary @payload.json \
                "$MM_WEBHOOK" || true
            '''
        }
    } catch (err) {
        echo "Mattermost notify failed: ${err}"
    }
}

pipeline {
    agent any

    environment {
        // 프로젝트 배포 경로
        DEPLOY_DIR = '/srv/trippick/app'
        // 빌드 로그 파일 (실패 시 Mattermost에 에러 로그 첨부용)
        LOG_FILE = 'jenkins-console.log'
    }

    stages {
        // 초기화: 로그 파일 생성 및 커밋 정보 수집
        stage('Init') {
            steps {
                sh "rm -f ${WORKSPACE}/${LOG_FILE} && touch ${WORKSPACE}/${LOG_FILE}"
                script {
                    env.COMMIT_MSG = sh(script: "cd ${DEPLOY_DIR} && git log -1 --pretty=%s", returnStdout: true).trim()
                }
            }
        }

        // 최신 코드 가져오기
        stage('Pull') {
            steps {
                sh "cd ${DEPLOY_DIR} && git pull origin infra/docker-setup 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
            }
        }

        // Docker 이미지 빌드
        stage('Build') {
            steps {
                sh "cd ${DEPLOY_DIR} && docker compose build backend 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
                sh "cd ${DEPLOY_DIR} && docker compose build frontend 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
            }
        }

        // 컨테이너 배포 (재시작)
        stage('Deploy') {
            steps {
                sh "cd ${DEPLOY_DIR} && docker compose up -d 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
            }
        }

        // 댕글링 이미지 정리
        stage('Cleanup') {
            steps {
                sh "docker image prune -f"
            }
        }
    }

    // 빌드 결과 Mattermost 알림
    post {
        success {
            script {
                def rawBranch = env.GIT_BRANCH ?: "unknown"
                def branch = rawBranch.replaceFirst(/^origin\//, "")
                def duration = currentBuild.durationString.replace(' and counting', '')
                sendMMNotify(true, [
                    mention : "@here",
                    branch  : branch,
                    commit  : env.COMMIT_MSG,
                    duration: duration,
                    action  : "Deploy",
                    buildUrl: env.BUILD_URL
                ])
            }
        }
        failure {
            script {
                def rawBranch = env.GIT_BRANCH ?: "unknown"
                def branch = rawBranch.replaceFirst(/^origin\//, "")
                def duration = currentBuild.durationString.replace(' and counting', '')
                // 로그 파일에서 마지막 200줄 수집 (tee로 기록한 파일)
                def details = ''
                try {
                    details = sh(script: "tail -n 200 ${WORKSPACE}/${LOG_FILE}", returnStdout: true).trim()
                    if (details.length() > 4000) {
                        details = details.substring(details.length() - 4000)
                    }
                } catch (err) {
                    details = "에러 로그 수집 실패: ${err}"
                }
                sendMMNotify(false, [
                    mention : "@here",
                    branch  : branch,
                    commit  : env.COMMIT_MSG,
                    duration: duration,
                    action  : "Deploy",
                    details : details,
                    buildUrl: env.BUILD_URL
                ])
            }
        }
    }
}
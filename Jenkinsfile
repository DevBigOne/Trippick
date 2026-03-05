// Mattermost 알림 함수
def sendMMNotify(boolean success, Map info) {
    try {
        def action = info.action ?: "Build"
        def emoji = success ? ":jenkins7:" : ":angry_jenkins:"
        def statusMsg = success ? "성공 ✅" : "실패 ❌"
        def color = success ? "#36a64f" : "#dc3545"

        // 상단 메인 텍스트 (알림 및 링크)
        def mainText = "### ${emoji} ${action} ${statusMsg}\n"
        def links = []
        if (info.mention) links << "${info.mention}"
        if (info.buildUrl) links << "[빌드 결과 확인](${info.buildUrl})"
        mainText += links.join(" ｜ ")

        // 세부 정보 (첨부 그리드)
        def fields = []

        // 1줄: Branch (전체 가로)
        if (info.branch) {
            fields << [short: false, title: "Branch", value: "`${info.branch}`"]
        }

        // 2줄: Commit (전체 가로)
        if (info.commit) {
            fields << [short: false, title: "Commit", value: info.commit]
        }

        // 3줄: Build (번호 + 소요시간 결합)
        // 성공 시 전체 가로, 실패 시 Failed Stage와 나란히 배치
        def buildValue = "`${env.BUILD_NUMBER}`"
        if (info.duration) buildValue += " \u00b7 ${info.duration}"
        fields << [short: !success, title: "Build", value: buildValue]

        // 실패 시: Failed Stage (우측 배치)
        if (!success && info.failedStage) {
            fields << [short: true, title: "Failed Stage", value: "`${info.failedStage}`"]
        }

        def attachments = []

        // 첫 번째 첨부: 빌드 정보 필드 (색상 바)
        attachments << [
            color : color,
            fields: fields
        ]

        // 두 번째 첨부: 에러 로그 (필드 아래에 표시)
        if (!success && info.details) {
            attachments << [
                color: color,
                text : "**Error Log:**\n```text\n${info.details}\n```"
            ]
        }

        def payload = [
            username   : "Jenkins",
            icon_emoji : emoji,
            text       : mainText,
            attachments: attachments
        ]

        writeFile file: 'payload.json', text: groovy.json.JsonOutput.toJson(payload)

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
                script { env.FAILED_STAGE = 'Init' }
                sh "rm -f ${WORKSPACE}/${LOG_FILE} && touch ${WORKSPACE}/${LOG_FILE}"
                script {
                    env.COMMIT_MSG = sh(script: "cd ${DEPLOY_DIR} && git log -1 --pretty=%s", returnStdout: true).trim()
                }
            }
        }

        // 최신 코드 가져오기
        stage('Pull') {
            steps {
                script { env.FAILED_STAGE = 'Pull' }
                sh "cd ${DEPLOY_DIR} && git pull origin infra/docker-setup 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
            }
        }

        // Docker 이미지 빌드
        stage('Build') {
            steps {
                script { env.FAILED_STAGE = 'Build' }
                sh 'exit 1'   // 의도적 실패 (테스트 후 삭제)
                sh "cd ${DEPLOY_DIR} && docker compose build backend 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
                sh "cd ${DEPLOY_DIR} && docker compose build frontend 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
            }
        }

        // 컨테이너 배포 (재시작)
        stage('Deploy') {
            steps {
                script { env.FAILED_STAGE = 'Deploy' }
                sh "cd ${DEPLOY_DIR} && docker compose up -d 2>&1 | tee -a ${WORKSPACE}/${LOG_FILE}"
            }
        }

        // 댕글링 이미지 정리
        stage('Cleanup') {
            steps {
                script { env.FAILED_STAGE = 'Cleanup' }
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
                details = "Error log collection failed: ${err}"
                }
                sendMMNotify(false, [
                    mention    : "@here",
                    branch     : branch,
                    commit     : env.COMMIT_MSG,
                    duration   : duration,
                    action     : "Deploy",
                    failedStage: env.FAILED_STAGE ?: "unknown",
                    details    : details,
                    buildUrl   : env.BUILD_URL
                ])
            }
        }
    }
}
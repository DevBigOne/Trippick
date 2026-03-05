// Mattermost 알림 함수
def sendMMNotify(boolean success, Map info) {
    try {
        def action = info.action ?: "Build"
        def emoji = success ? ":jenkins7:" : ":angry_jenkins:"
        def statusMsg = success ? "성공 ✅" : "실패 ❌"
        def color = success ? "#36a64f" : "#dc3545"

        // 1) 상단 메인 텍스트 (알림 및 링크)
        def mainText = "### ${emoji} ${action} ${statusMsg}\n"
        def links = []
        if (info.mention) links << "${info.mention}"
        if (info.buildUrl) links << "[Jenkins 빌드 결과 확인](${info.buildUrl})"
        mainText += links.join(" ｜ ")

        // 2) 세부 정보 (첨부 그리드)
        // Mattermost attachments의 'short: true' 필드는 2개씩 묶여서 한 줄(좌우)로 출력됩니다.
        def fields = []

        // 첫 번째 줄: (좌) 브랜치 / (우) 빌드 번호
        if (info.branch) {
            fields << [short: true, title: "브랜치", value: "`${info.branch}`"]
        }
        fields << [short: true, title: "빌드 번호", value: "`${env.BUILD_NUMBER}`"]
        
        // 두 번째 줄: 최근 커밋 (가로 전체 차지)
        if (info.commit) {
            fields << [short: false, title: "최근 커밋", value: info.commit]
        }
        
        // 세 번째 줄: (좌) 소요 시간 / (우) 실패 시 Stage (성공 시엔 소요시간만 가로 전체)
        if (info.duration) {
            // 실패 시 우측에 Stage를 넣어야 하므로 short: true로 설정하여 절반만 차지하도록 함
            // 성공 시에는 뒤에 따라오는 short 필드가 없으면 자동으로 다음 줄로 넘어가며 사실상 혼자 차지하게 됨 (클라이언트에 따라 다름)
            // 확실하게 하려면 성공/실패 여부에 따라 short 값을 다르게 줄 수도 있지만, 일관성을 위해 short: true 사용
            def durationShort = !success ? true : false
            fields << [short: durationShort, title: "소요 시간", value: info.duration]
        }
        
        if (!success) {
            def failedStage = env.STAGE_NAME ?: "unknown"
            fields << [short: true, title: "실패 Stage", value: "`${failedStage}`"]
        }

        def attachment = [
            color : color,
            fields: fields
        ]

        // 실패 시 에러 로그를 Attachment Text에 표시
        if (!success && info.details) {
            attachment.text = "**에러 로그:**\n```text\n${info.details}\n```"
        }

        def payload = [
            username   : "Jenkins",
            icon_emoji : emoji,
            text       : mainText,
            attachments: [attachment]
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
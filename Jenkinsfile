// Mattermost 알림 함수
def sendMMNotify(boolean success, Map info) {
    try {
        def action = info.action ?: "Build"
        def titleLine = success ? "## :jenkins7: ${action} 성공 ✅"
                                : "## :angry_jenkins: ${action} 실패 ❌"

        def lines = []
        if (info.mention)  lines << "**알림**: ${info.mention}"
        if (info.branch)   lines << "**브랜치**: ${info.branch}"
        if (info.commit)   lines << "**커밋**: ${info.commit}"
        if (info.duration) lines << "**소요시간**: ${info.duration}"
        if (info.siteUrl)  lines << "**사이트**: [${info.siteUrl}](${info.siteUrl})"
        if (info.buildUrl) lines << "**Jenkins**: [빌드 보기](${info.buildUrl})"

        if (!success && info.details) {
            lines << "**에러 로그**:\n```\n${info.details}\n```"
        }

        def text = "${titleLine}\n" + (lines ? ("\n" + lines.join("\n")) : "")

        writeFile file: 'payload.json', text: groovy.json.JsonOutput.toJson([
            text      : text,
            username  : "Jenkins",
            icon_emoji: success ? ":jenkins7:" : ":angry_jenkins:"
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
        // 서비스 도메인
        SITE_URL = 'https://trippick.duckdns.org'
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
                    siteUrl : env.SITE_URL,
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
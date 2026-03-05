pipeline {
    agent any

    environment {
        // 프로젝트 배포 경로
        DEPLOY_DIR = '/srv/trippick/app'
    }

    stages {
        // 최신 코드 가져오기
        stage('Pull') {
            steps {
                sh "cd ${DEPLOY_DIR} && git pull origin infra/docker-setup"
            }
        }

        // Docker 이미지 빌드
        stage('Build') {
            steps {
                sh "cd ${DEPLOY_DIR} && docker compose build backend"
                sh "cd ${DEPLOY_DIR} && docker compose build frontend"
            }
        }

        // 컨테이너 배포 (재시작)
        stage('Deploy') {
            steps {
                sh "cd ${DEPLOY_DIR} && docker compose up -d"
            }
        }

        // 댕글링 이미지 정리
        stage('Cleanup') {
            steps {
                sh "docker image prune -f"
            }
        }
    }

    // 빌드 결과 Mattermost 알림 (성공/실패별 아이콘 분리)
    post {
        success {
            mattermostSend(
                color: 'good',
                icon: 'https://www.jenkins.io/images/logos/jenkins/jenkins.png',
                message: "✅ 배포 성공: ${env.JOB_NAME} #${env.BUILD_NUMBER}\n브랜치: ${env.GIT_BRANCH}\nJenkins: <${env.BUILD_URL}|빌드 보기>"
            )
        }
        failure {
            mattermostSend(
                color: 'danger',
                icon: 'https://www.jenkins.io/images/logos/fire/fire.png',
                message: "❌ 배포 실패: ${env.JOB_NAME} #${env.BUILD_NUMBER}\n브랜치: ${env.GIT_BRANCH}\nJenkins: <${env.BUILD_URL}|빌드 보기>"
            )
        }
    }
}
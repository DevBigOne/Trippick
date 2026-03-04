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

    // 빌드 결과 알림 (성공/실패)
    post {
        success {
            echo '✅ 배포 성공!'
        }
        failure {
            echo '❌ 배포 실패! 로그를 확인하세요.'
        }
    }
}
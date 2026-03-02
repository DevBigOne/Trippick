# ── 1단계: 빌드 스테이지 ──
FROM node:22-alpine AS builder
WORKDIR /app

# npm 대신 pnpm을 먼저 설치합니다
RUN npm install -g pnpm

# package.json과 pnpm-lock.yaml 두 개를 먼저 복사합니다.
COPY package.json pnpm-lock.yaml ./

# 빠르고 안전한 pnpm 설치 (frozen-lockfile은 npm ci와 동일한 역할)
RUN pnpm install --frozen-lockfile

COPY . .

# ★ Vite 환경변수를 빌드 시점에 주입받기 위한 ARG 선언
ARG VITE_VUE_API_URL=/api
ARG VITE_KAKAO_MAP_API_KEY=

# ARG → ENV 변환 (RUN 명령에서 사용 가능하도록)
ENV VITE_VUE_API_URL=$VITE_VUE_API_URL
ENV VITE_KAKAO_MAP_API_KEY=$VITE_KAKAO_MAP_API_KEY

# 빌드 실행 
RUN pnpm run build

# ── 2단계: 실행 스테이지 ──
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# Certbot 인증용 디렉토리 미리 생성
RUN mkdir -p /var/www/certbot

# 기본 Nginx 파일 제거 후 빌드 결과물 복사
RUN rm -rf ./*
COPY --from=builder /app/dist ./

# 커스텀 Nginx 설정 복사 (아래 B-3 항목)
COPY ./nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
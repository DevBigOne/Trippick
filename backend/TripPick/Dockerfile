# ── 1단계: 빌드 스테이지 ──
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app

# Maven Wrapper 및 pom.xml 복사 (의존성 레이어 캐시 활용)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# 윈도우 환경에서 작성된 스크립트의 줄바꿈 문자 변환 + 실행 권한 부여
RUN sed -i 's/\r$//' ./mvnw && chmod +x ./mvnw

# 소스코드 복사 및 빌드 (테스트 제외)
COPY src ./src
RUN ./mvnw clean package -DskipTests

# ── 2단계: 실행 스테이지 ──
FROM eclipse-temurin:17-jre
WORKDIR /app

# 빌드 결과물(jar)만 복사
COPY --from=builder /app/target/*.jar app.jar

# 파일 업로드 디렉토리 생성
RUN mkdir -p /app/uploads

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
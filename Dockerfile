# 1. Собираем React. Результат — папка /frontend/dist.
FROM node:24-bookworm-slim AS frontend-build
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Кладём готовый React в static и собираем Java-приложение.
FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /build
COPY pom.xml ./
COPY src/ ./src/
COPY --from=frontend-build /frontend/dist/ ./src/main/resources/static/
RUN mvn -B -DskipTests package

# 3. В итоговый образ берём Java и готовый JAR.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend-build /build/target/vet-clinic-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
# syntax=docker/dockerfile:1
FROM node:24-bookworm-slim AS web-build
WORKDIR /build/frontend
COPY frontend/package*.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm test && npm run build

FROM maven:3.9-eclipse-temurin-25 AS java-build
WORKDIR /build/backend
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=web-build /build/frontend/dist/foodsystem/browser/ ./src/main/resources/static/
RUN mvn -B --no-transfer-progress verify

FROM eclipse-temurin:25-jre-jammy AS runtime
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir /data && chown 10001:10001 /data /app
COPY --from=java-build --chown=10001:10001 /build/backend/target/foodsystem-0.1.0.jar /app/foodsystem.jar
USER 10001:10001
ENV FOODSYSTEM_DATA_DIR=/data
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=45s --retries=4 CMD curl -fsS http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["java","-jar","/app/foodsystem.jar"]

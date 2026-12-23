# Native runtime image: the JAR was compiled and tested by GitHub Actions.
FROM eclipse-temurin:25-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir /data && chown 10001:10001 /data /app
COPY --chown=10001:10001 foodsystem.jar /app/foodsystem.jar
USER 10001:10001
ENV FOODSYSTEM_DATA_DIR=/data
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=45s --retries=4 CMD curl -fsS http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["java","-jar","/app/foodsystem.jar"]

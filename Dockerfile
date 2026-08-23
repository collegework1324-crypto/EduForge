FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app
COPY . .

RUN mkdir -p /app/app_classes && \
    CP=$(echo lib/*.jar | tr ' ' ':') && \
    javac -encoding UTF-8 -cp "$CP" -d /app/app_classes \
    src/main/java/com/eduforge/*.java \
    src/main/java/com/eduforge/controller/*.java \
    src/main/java/com/eduforge/dao/*.java \
    src/main/java/com/eduforge/model/*.java \
    src/main/java/com/eduforge/service/*.java \
    src/main/java/com/eduforge/util/*.java

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /app/app_classes /app/app_classes
COPY --from=builder /app/lib /app/lib
COPY --from=builder /app/src/main/webapp /app/src/main/webapp

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "/app/app_classes:/app/lib/*", "com.eduforge.ServerLauncher"]

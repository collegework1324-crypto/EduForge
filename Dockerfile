# Multi-stage Java 21 Build for Railway Production
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app
COPY . .

RUN mkdir -p /app/app_classes && \
    find src/main/java -name "*.java" > sources.txt && \
    javac -encoding UTF-8 -cp "lib/*" -d /app/app_classes @sources.txt

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /app/app_classes /app/app_classes
COPY --from=builder /app/lib /app/lib
COPY --from=builder /app/src/main/webapp /app/src/main/webapp

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "/app/app_classes:/app/lib/*", "com.eduforge.ServerLauncher"]

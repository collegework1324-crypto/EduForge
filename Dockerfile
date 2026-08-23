# Multi-stage Java 21 Build for Railway Production
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app
COPY . .

RUN mkdir -p build/classes src/main/webapp/WEB-INF/classes && \
    find src/main/java -name "*.java" > sources.txt && \
    javac -encoding UTF-8 -cp "lib/*" -d build/classes @sources.txt && \
    cp -r build/classes/* src/main/webapp/WEB-INF/classes/ 2>/dev/null || true

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /app /app

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "build/classes:lib/*", "com.eduforge.ServerLauncher"]

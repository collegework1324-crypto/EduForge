# Multi-stage Dockerfile for EduForge Platform
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy dependency libraries and source files
COPY lib /app/lib
COPY src /app/src

# Compile Java source code into build/classes
RUN mkdir -p /app/build/classes && \
    find src -name "*.java" > sources.txt && \
    javac -encoding UTF-8 -cp "lib/*" -d /app/build/classes @sources.txt

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy compiled classes, dependencies, and web application root
COPY --from=builder /app/build/classes /app/build/classes
COPY lib /app/lib
COPY src/main/webapp /app/src/main/webapp

EXPOSE 8080

CMD ["java", "-cp", "build/classes:lib/*", "com.eduforge.ServerLauncher"]

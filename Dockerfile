# Stage 1: Build shaded executable fat JAR with Maven and populate WEB-INF/classes
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY lib ./lib
COPY src ./src

RUN mvn -DskipTests clean package && \
    mkdir -p src/main/webapp/WEB-INF/classes && \
    cp -r target/classes/* src/main/webapp/WEB-INF/classes/

# Stage 2: Ultra-lightweight JDK 21 Runtime Container
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /app/target/EduForge.jar /app/EduForge.jar
COPY --from=builder /app/src/main/webapp /app/src/main/webapp

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-jar", "/app/EduForge.jar"]

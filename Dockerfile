# Stage 1: Clean Java compilation with official Maven JDK 21 builder
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY lib ./lib
COPY src ./src

RUN mvn -DskipTests clean compile

# Stage 2: Production JRE 21 Runtime
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /app/target/classes /app/target/classes
COPY --from=builder /app/lib /app/lib
COPY --from=builder /app/src/main/webapp /app/src/main/webapp

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "target/classes:lib/*", "com.eduforge.ServerLauncher"]

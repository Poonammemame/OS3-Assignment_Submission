# Stage 1: Build Spring Boot Backend with embedded Frontend assets
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app/backend
COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B
COPY backend/src ./src
COPY frontend ./src/main/resources/static
RUN mvn package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app
RUN mkdir -p /app/data
COPY --from=builder /app/backend/target/task-manager-backend-1.0.0.jar app.jar

ENV PORT=8080
ENV SPRING_DATASOURCE_URL=jdbc:sqlite:/app/data/taskpulse.db

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

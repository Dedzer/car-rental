# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Copy gradle wrapper and build files first to leverage Docker layer caching
COPY gradlew .
RUN chmod +x gradlew
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Warm up the daemon and download dependencies
RUN ./gradlew --no-daemon dependencies || true

# Copy source and build the application
COPY src src
RUN ./gradlew bootJar --no-daemon

# Stage 2: Run
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Ensure we copy only the executable jar
COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

# Explicitly bind to 0.0.0.0 for containerized environments
ENTRYPOINT ["java", "-Dserver.address=0.0.0.0", "-jar", "app.jar"]

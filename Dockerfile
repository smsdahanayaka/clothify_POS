# Note: JavaFX is a desktop app and cannot run in a headless Docker container
# This Dockerfile is for building the project only (CI/CD usage)
# To run the app, use: mvn javafx:run (on a machine with display)

# === Stage 1: Build ===
FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# === Stage 2: Package ===
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
CMD ["echo", "JavaFX desktop app - run locally with: mvn javafx:run"]

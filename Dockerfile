# Use Java 17 as base image
FROM bellsoft/liberica-openjdk-alpine:17

# Working directory
WORKDIR /app

# Copy the Spring Boot JAR file into the container
COPY target/booknest-advanced-0.0.1-SNAPSHOT.jar app.jar

# Expose application port
EXPOSE 8098

# Run application
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]
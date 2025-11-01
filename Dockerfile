# Use OpenJDK 21 as the base image
FROM  amazoncorretto:21-alpine3.19

# Set working directory
WORKDIR /app

# Install curl and clean cache
RUN apk update && apk add --no-cache curl

# Copy the pre-built JAR file
COPY build/libs/security-demo-0.0.1-SNAPSHOT.jar app.jar

# Expose the port the app runs on
EXPOSE 8080

# Environment variables for database connection
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://172.17.0.2:5432/test_db
ENV SPRING_DATASOURCE_USERNAME=user
ENV SPRING_DATASOURCE_PASSWORD=password
ENV SPRING_PROFILES_ACTIVE=dev

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

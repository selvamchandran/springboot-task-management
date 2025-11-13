# Use Eclipse Temurin JDK 21 (official OpenJDK build)
FROM eclipse-temurin:21-jdk

# Set working directory
WORKDIR /app

# Copy the jar from the build context
# COPY target/taskmanagement.jar app.jar
COPY target/*.jar app.jar

# Expose port
EXPOSE 8080

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]

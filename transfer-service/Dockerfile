# Use OpenJDK 17
FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Copy the built jar
COPY build/libs/transfer-service-0.0.1.jar app.jar

# Copy wait-for-it script to wait for accounts-service
COPY wait-for-it.sh /app/wait-for-it.sh
RUN chmod +x /app/wait-for-it.sh

EXPOSE 8085

# Wait for accounts-service and then start the app
#ENTRYPOINT ["java", "-jar", "app.jar"]
ENTRYPOINT ["./wait-for-it.sh", "accounts-service:8080", "--", "java", "-jar", "app.jar"]

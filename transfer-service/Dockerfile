# The jar is built beforehand by Maven at the root of the project:
#   mvn clean package -DskipTests
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/transfer-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]

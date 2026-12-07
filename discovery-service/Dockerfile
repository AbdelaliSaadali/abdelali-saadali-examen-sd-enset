# The jar is built beforehand by Maven at the root of the project:
#   mvn clean package -DskipTests
FROM eclipse-temurin:21-jre
LABEL org.opencontainers.image.source="https://github.com/AbdelaliSaadali/abdelali-saadali-examen-sd-enset"
WORKDIR /app
COPY target/discovery-service-1.0.0.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]

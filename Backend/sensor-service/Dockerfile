# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8086
ADD target/sensor-service.jar sensor-service.jar
ENTRYPOINT ["java", "-jar", "sensor-service.jar"]

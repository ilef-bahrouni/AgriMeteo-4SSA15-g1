# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8088
ADD target/weather-service.jar weather-service.jar
ENTRYPOINT ["java", "-jar", "weather-service.jar"]

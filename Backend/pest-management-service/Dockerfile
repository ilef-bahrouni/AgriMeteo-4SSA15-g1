# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8089
ADD target/pest-management-service.jar pest-management-service.jar
ENTRYPOINT ["java", "-jar", "pest-management-service.jar"]

# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8084
ADD target/irrigation-service.jar irrigation-service.jar
ENTRYPOINT ["java", "-jar", "irrigation-service.jar"]

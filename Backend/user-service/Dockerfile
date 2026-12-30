# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8083
ADD target/user-service.jar user-service.jar
ENTRYPOINT ["java", "-jar", "user-service.jar"]

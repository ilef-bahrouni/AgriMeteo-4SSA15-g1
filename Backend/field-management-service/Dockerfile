# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8082
ADD target/field-management-service.jar field-management-service.jar
ENTRYPOINT ["java", "-jar", "field-management-service.jar"]

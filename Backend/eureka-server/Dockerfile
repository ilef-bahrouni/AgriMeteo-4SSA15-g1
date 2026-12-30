# Atelier Docker : generer d'abord le jar avec "mvn clean package"
FROM eclipse-temurin:21
EXPOSE 8761
ADD target/eureka-server.jar eureka-server.jar
ENTRYPOINT ["java", "-jar", "eureka-server.jar"]

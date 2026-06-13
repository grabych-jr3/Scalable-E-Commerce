FROM eclipse-temurin:latest

COPY /target/api-gateway-v1.jar api-gateway.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "api-gateway.jar"]
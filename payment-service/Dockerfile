FROM eclipse-temurin:latest

COPY /target/payment-service-v1.jar payment-service.jar

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "/payment-service.jar"]
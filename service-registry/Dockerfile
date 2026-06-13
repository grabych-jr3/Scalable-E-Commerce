FROM eclipse-temurin:latest

COPY /target/service-registry-v1.jar service-registry.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "/service-registry.jar"]
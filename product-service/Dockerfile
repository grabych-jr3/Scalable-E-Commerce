FROM eclipse-temurin:latest

COPY /target/product-service-v1.jar product-service.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/product-service.jar"]
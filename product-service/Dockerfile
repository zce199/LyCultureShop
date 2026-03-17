FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/product-service-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8003
ENTRYPOINT ["java","-jar","/app/app.jar"]

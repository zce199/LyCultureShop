FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/order-service-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8001
ENTRYPOINT ["java","-jar","/app/app.jar"]

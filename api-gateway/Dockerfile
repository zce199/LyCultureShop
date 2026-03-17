FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/api-gateway-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 9010
ENTRYPOINT ["java","-jar","/app/app.jar"]

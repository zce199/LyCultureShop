FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/file-service-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8004
ENTRYPOINT ["java","-jar","/app/app.jar"]

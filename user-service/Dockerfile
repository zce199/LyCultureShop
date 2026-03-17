FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/user-service-1.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8002
ENTRYPOINT ["java","-jar","/app/app.jar"]

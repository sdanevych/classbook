FROM eclipse-temurin:21
WORKDIR /app
COPY target/classbook.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
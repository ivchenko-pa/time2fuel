FROM eclipse-temurin:25-jre
ADD backend/target/app.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
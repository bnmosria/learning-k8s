FROM eclipse-temurin:21-jdk-alpine
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar
VOLUME /data
ENTRYPOINT ["java", "-jar", "/app.jar"]

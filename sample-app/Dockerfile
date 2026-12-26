FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/sample-app.jar app.jar
ARG APP_VERSION=dev
ENV APP_VERSION=$APP_VERSION
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

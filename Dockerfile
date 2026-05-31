FROM gradle:8.10.2-jdk17 AS build
WORKDIR /workspace
COPY . .
ARG APP_MODULE
RUN gradle :apps:${APP_MODULE}:bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG APP_MODULE
COPY --from=build /workspace/apps/${APP_MODULE}/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]


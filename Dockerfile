FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*.jar /app/app.jar

ENV DB_URL=jdbc:postgresql://db:5432/error_free_text
ENV DB_USER=eft
ENV DB_PASSWORD=eft

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]


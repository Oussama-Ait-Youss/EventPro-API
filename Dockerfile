FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/eventpro_api-0.0.1-SNAPSHOT.jar app.jar

RUN groupadd --system eventpro \
    && useradd --system --gid eventpro eventpro

USER eventpro

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
FROM eclipse-temurin:17-jre

WORKDIR /app

RUN groupadd -r ridex && useradd -r -g ridex ridex

COPY --chown=ridex:ridex target/Taxi_booking-0.0.1-SNAPSHOT.jar app.jar

USER ridex

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
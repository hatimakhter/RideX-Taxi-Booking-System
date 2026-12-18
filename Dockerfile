# Stage 1: Build Application
FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

RUN chmod +x mvnw

RUN ./mvnw -B dependency:go-offline

COPY src/ src/

RUN ./mvnw -B clean package \
    -Dtest=FareServiceTest,BookingServiceImplTest,PaymentServiceImplTest

# Stage 2: Run Application
FROM eclipse-temurin:17-jre

WORKDIR /app

RUN groupadd -r ridex && useradd -r -g ridex ridex

COPY --from=builder --chown=ridex:ridex \
    /app/target/Taxi_booking-0.0.1-SNAPSHOT.jar app.jar

USER ridex

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
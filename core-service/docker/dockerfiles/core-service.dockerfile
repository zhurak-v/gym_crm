
FROM maven:3.9.12-eclipse-temurin-21 AS builder

WORKDIR /build

COPY pom.xml .

RUN --mount=type=cache,target=/root/.m2/repository \
    mvn dependency:go-offline

COPY src/ ./src

RUN --mount=type=cache,target=/root/.m2/repository \
    mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /build/target/core-service-1.0-SNAPSHOT.jar app.jar

ENV SPRING_PROFILES_ACTIVE=production

ENTRYPOINT ["java", "-jar", "app.jar"]

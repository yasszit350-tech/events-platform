FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY security-common/pom.xml security-common/pom.xml
COPY auth-service/pom.xml auth-service/pom.xml
COPY catalog-service/pom.xml catalog-service/pom.xml
COPY booking-service/pom.xml booking-service/pom.xml
COPY ticket-service/pom.xml ticket-service/pom.xml
COPY security-common/src security-common/src
COPY catalog-service/src catalog-service/src
RUN mvn -q -pl catalog-service -am package -DskipTests
FROM eclipse-temurin:17-jre
COPY --from=build /workspace/catalog-service/target/catalog-service-1.0.0.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]

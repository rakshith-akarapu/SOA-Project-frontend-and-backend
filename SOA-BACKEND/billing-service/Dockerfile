FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace

COPY pom.xml .
COPY common-security/pom.xml common-security/pom.xml
COPY eureka-server/pom.xml eureka-server/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY auth-service/pom.xml auth-service/pom.xml
COPY service-center-service/pom.xml service-center-service/pom.xml
COPY booking-service/pom.xml booking-service/pom.xml
COPY record-service/pom.xml record-service/pom.xml
COPY billing-service/pom.xml billing-service/pom.xml

COPY common-security/src common-security/src
COPY billing-service/src billing-service/src
RUN mvn -B -pl common-security,billing-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/billing-service/target/billing-service-*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM maven:3.8.7-eclipse-temurin-17 AS builder

WORKDIR /workspace

COPY pom.xml .
COPY common-lib common-lib
COPY patient-service patient-service
COPY appointment-service appointment-service
COPY report-service report-service

RUN mvn -B -pl appointment-service -am -DskipTests package

FROM eclipse-temurin:17-jre

WORKDIR /app

ARG JAR_FILE=appointment-service/target/appointment-service-0.0.1-SNAPSHOT.jar

COPY --from=builder /workspace/${JAR_FILE} /app/app.jar

ENV JAVA_OPTS="-Xmx512m"
ENV SERVER_PORT=8081

EXPOSE 8081

ENTRYPOINT ["java","-jar","/app/app.jar"]
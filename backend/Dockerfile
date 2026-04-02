# syntax=docker/dockerfile:1.7

FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package && cp target/*SNAPSHOT.jar /tmp/app.jar

FROM eclipse-temurin:17-jre-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends tesseract-ocr tesseract-ocr-por \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=build /tmp/app.jar /app/app.jar

RUN mkdir -p /app/uploads

ENV OCR_TESSDATA_PATH=/usr/share/tesseract-ocr/4.00/tessdata
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

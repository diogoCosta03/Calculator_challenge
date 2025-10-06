FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace/app

COPY pom.xml ./
COPY core/pom.xml ./core/
COPY calculator/pom.xml ./calculator/
COPY rest/pom.xml ./rest/

RUN mvn dependency:go-offline -pl rest -am || true

COPY core/src ./core/src
COPY calculator/src ./calculator/src
COPY rest/src ./rest/src

RUN mvn clean package  -pl rest -am

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /workspace/app/rest/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
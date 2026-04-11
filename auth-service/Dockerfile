FROM maven:3.9.5-eclipse-temurin-21 AS build

WORKDIR /app

# Ana klasörden kopyalıyoruz artık
COPY pom.xml ./pom.xml
COPY auth-service/pom.xml ./auth-service/pom.xml

RUN mvn -f auth-service/pom.xml dependency:go-offline -B

COPY auth-service/src ./auth-service/src

RUN mvn -f auth-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /app/auth-service/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
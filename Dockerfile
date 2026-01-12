# Build stage
FROM maven:3.9-eclipse-temurin-24 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests package

# Run stage
FROM eclipse-temurin:24-jre
WORKDIR /app
EXPOSE 8080
COPY --from=build /app/target/minikadimlar-backend-1.0.0.jar /app/app.jar


CMD ["java", "-jar", "/app/app.jar"]

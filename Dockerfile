# Build stage
FROM maven:3.9.9-eclipse-temurin-23 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY .mvn ./.mvn
COPY mvnw .
COPY mvnw.cmd .
# Convert line endings for mvnw just in case and make it executable
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
# Package the application
RUN ./mvnw clean package -DskipTests

# Run stage
FROM eclipse-temurin:23-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

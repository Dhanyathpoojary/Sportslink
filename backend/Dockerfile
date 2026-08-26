# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN addgroup --system sportlink && adduser --system --ingroup sportlink sportlink
COPY --from=build /app/target/sportlink-backend-*.jar app.jar
USER sportlink
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

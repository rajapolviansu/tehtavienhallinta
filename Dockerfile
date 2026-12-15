# --- Vaihe 1: rakennus (Maven + Java 21, Vaadinin tuotantopaketti) ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -q -Pproduction -DskipTests package

# --- Vaihe 2: ajoympäristö (vain JRE) ---
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --create-home appuser
COPY --from=build /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

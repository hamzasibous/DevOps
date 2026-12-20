# syntax=docker/dockerfile:1
# ---------------------------------------------------------------------------
# Devoir 2 - image du registre de modeles ML (API Spring Boot / Java 17)
# ---------------------------------------------------------------------------

# --- Etape 1 : compilation -------------------------------------------------
# Les tests ont deja ete executes par le job "Build" du pipeline ; ici on
# produit uniquement le jar executable (fat jar Spring Boot).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests clean package

# --- Etape 2 : image d'execution -------------------------------------------
# JRE seul, utilisateur non-root, uniquement le jar : surface d'attaque
# reduite et image legere.
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /build/target/tp1-0.0.1-SNAPSHOT.jar /app/app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

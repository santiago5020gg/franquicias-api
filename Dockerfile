# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

# Las dependencias se resuelven en una capa aparte: mientras el pom.xml
# no cambie, Docker reutiliza esta capa y las siguientes builds son rápidas.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etapa 2: ejecución ----------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Ejecutar como usuario sin privilegios: si alguien compromete la app,
# no obtiene root dentro del contenedor.
RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build /build/target/*.jar app.jar
RUN chown spring:spring app.jar

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
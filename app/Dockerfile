# Etapa 1: Construcción del JAR con Maven
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Etapa 2: Ejecución ligera en producción
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copiamos el JAR generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Exponemos el puerto estándar
EXPOSE 8080

# Limitamos la RAM a 350MB para evitar reinicios en el plan gratuito de Render (512MB)
ENTRYPOINT ["java", "-Xmx350m", "-Xms256m", "-jar", "app.jar"]

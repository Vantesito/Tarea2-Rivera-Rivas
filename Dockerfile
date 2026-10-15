# Etapa 1: compilar el JAR dentro de Docker (no requiere compilar antes)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY demo/pom.xml .
COPY demo/src ./src
RUN mvn -B -q -DskipTests package

# Etapa 2: construir un JRE mínimo con jlink (solo los módulos necesarios)
FROM eclipse-temurin:21-jdk-alpine AS jre
RUN jlink \
    --add-modules java.base,java.logging,java.xml,java.naming,java.desktop,java.management,java.instrument,java.prefs,java.sql,java.net.http,java.security.jgss,java.security.sasl,jdk.unsupported,jdk.crypto.ec \
    --strip-debug --no-man-pages --no-header-files --compress=zip-6 \
    --output /jre-minimo

# Etapa 3: imagen final liviana
FROM alpine:3.21
WORKDIR /app

# Usuario sin privilegios (no root)
RUN addgroup -S app && adduser -S app -G app

COPY --from=jre /jre-minimo /opt/jre
COPY --from=build /app/target/*.jar app.jar

ENV JAVA_HOME=/opt/jre \
    PATH="/opt/jre/bin:${PATH}" \
    APP_ENV=production \
    APP_PORT=3001 \
    CSV_PATH=/data/compras.csv

EXPOSE 3001

USER app

ENTRYPOINT ["java", "-jar", "app.jar"]

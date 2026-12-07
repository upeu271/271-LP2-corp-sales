# syntax=docker/dockerfile:1
# Imagen de PRODUCCIÓN del backend (semana 13). Dos etapas:
#   1) build: JDK 21 + Maven Wrapper compilan y empaquetan el jar (sin pruebas: necesitan Oracle).
#   2) runtime: solo el JRE 21 y el jar "desarmado" en capas. El JDK, Maven y el código fuente NO viajan.
# Construir:  docker build -t sales-backend .        (o desde deploy/: docker compose build)

############################ 1) build ############################
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

# Primero solo lo que define las dependencias: si cambia el código pero no el pom.xml, Docker reutiliza
# esta capa y no vuelve a descargar medio internet.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src src
RUN ./mvnw -B -q package -DskipTests \
 && mkdir extraido \
 # Spring Boot separa el jar en capas: dependencias (cambian poco) y la aplicación (cambia siempre).
 && java -Djarmode=tools -jar target/sales-backend-*.jar extract --layers --launcher --destination extraido

############################ 2) runtime ############################
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Nunca como root: si alguien explota una falla de la app, queda encerrado en un usuario sin privilegios.
RUN addgroup -S sales && adduser -S -G sales sales

# Una capa por grupo, de la que menos cambia a la que más cambia: al publicar una versión nueva solo
# se vuelve a subir/descargar la última (unos cientos de KB) y no las dependencias (~90 MB).
COPY --from=build /workspace/extraido/dependencies/ ./
COPY --from=build /workspace/extraido/spring-boot-loader/ ./
COPY --from=build /workspace/extraido/snapshot-dependencies/ ./
COPY --from=build /workspace/extraido/application/ ./

USER sales
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod \
    # La JVM respeta el límite de memoria del contenedor: usa hasta el 75 % para el heap.
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

# wget viene en Alpine (curl no). readiness = la app arrancó y Oracle responde.
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health/readiness || exit 1

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]

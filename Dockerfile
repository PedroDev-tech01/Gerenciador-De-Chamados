# ---------- Etapa 1: build com Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q -P producao dependency:go-offline
COPY src ./src
RUN mvn -B -q -P producao package -DskipTests

# ---------- Etapa 2: imagem final enxuta, só com o JRE ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Roda sem privilégios de root
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/gerenciador-chamados-*.jar app.jar
USER app

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Duser.timezone=America/Sao_Paulo"
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:${PORT:-8080}/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]

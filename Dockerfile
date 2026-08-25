# Etapa 1: compilacion reproducible dentro del contenedor
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY polizas-domain/pom.xml polizas-domain/
COPY polizas-application/pom.xml polizas-application/
COPY polizas-infrastructure/pom.xml polizas-infrastructure/
COPY polizas-bootstrap/pom.xml polizas-bootstrap/
RUN mvn -B -q dependency:go-offline || true
COPY . .
RUN mvn -B clean package -DskipTests

# Etapa 2: imagen de ejecucion minima y sin usuario root
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S banconew && adduser -S polizas -G banconew
WORKDIR /app
COPY --from=build /workspace/polizas-bootstrap/target/polizas-banconew.jar app.jar
USER polizas
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC"
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s \
  CMD wget -q --spider http://localhost:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

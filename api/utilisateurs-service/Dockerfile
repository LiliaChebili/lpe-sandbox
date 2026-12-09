FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY api/annonces-service/pom.xml ./api/annonces-service/pom.xml
COPY api/utilisateurs-service/pom.xml ./api/utilisateurs-service/pom.xml
COPY infra/maven/settings.xml ./maven-settings.xml
COPY api/utilisateurs-service/src ./api/utilisateurs-service/src
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -s maven-settings.xml -B -ntp -pl api/utilisateurs-service -am -DskipTests package
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN groupadd --system lpe && useradd --system --gid lpe lpe
COPY --from=build --chown=lpe:lpe /workspace/api/utilisateurs-service/target/utilisateurs-service-0.1.0-SNAPSHOT.jar app.jar
USER lpe
EXPOSE 8083 8084
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]

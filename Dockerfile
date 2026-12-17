FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/ashkan-social-6.0.0.jar app.jar
RUN useradd --system --uid 10001 --create-home appuser && chown -R appuser:appuser /app
USER appuser
EXPOSE 8080
VOLUME ["/app/data"]
ENTRYPOINT ["java","-jar","/app/app.jar"]

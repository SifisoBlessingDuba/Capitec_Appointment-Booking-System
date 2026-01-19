FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY src ./src

RUN chmod +x ./mvnw && ./mvnw -B -DskipTests package
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=builder /workspace/target/*.jar ./app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

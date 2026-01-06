# Stage 1: build with Maven (alias: builder)
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

# copy project files and maven wrapper
COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY src ./src

# ensure the wrapper is executable and build with it (downloads Maven inside the container)
RUN chmod +x ./mvnw && ./mvnw -B -DskipTests package

# Stage 2: runtime
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app

# copy the jar from the builder stage
COPY --from=builder /workspace/target/*.jar ./app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

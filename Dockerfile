# ---- Stage 1: build the jar with the full JDK ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy only the build files first, so dependencies are cached until pom.xml changes
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -B -q dependency:go-offline

# Now copy the source and build. Tests run outside Docker (they need Docker themselves).
COPY src src
RUN ./mvnw -B -q package -DskipTests

# ---- Stage 2: run with only the JRE ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Run as a normal user, not root
RUN groupadd --system app && useradd --system --gid app --no-create-home app

COPY --from=build /workspace/target/*.jar app.jar
USER app

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

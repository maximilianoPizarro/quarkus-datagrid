# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

# Copy Maven files
COPY pom.xml .
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM registry.access.redhat.com/ubi8/openjdk-17:1.20

# Create work directory and set permissions as root
USER root
WORKDIR /work/

# Copy built artifacts from build stage
COPY --from=build /build/target/quarkus-app/lib/ /work/lib/
COPY --from=build /build/target/quarkus-app/*.jar /work/
COPY --from=build /build/target/quarkus-app/app/ /work/app/
COPY --from=build /build/target/quarkus-app/quarkus/ /work/quarkus/

# Set proper permissions
RUN chmod -R 755 /work && \
    chown -R 185:185 /work

EXPOSE 8080
USER 185

ENTRYPOINT ["java", "-jar", "/work/quarkus-run.jar"]

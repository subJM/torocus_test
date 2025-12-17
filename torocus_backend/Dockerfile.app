# Torocus Backend App Dockerfile
# Multi-stage build: Maven build + Distroless runtime
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

# Copy Maven wrapper and pom files
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
# Copy all pom.xml files for Maven to resolve dependencies
COPY torocus-common/pom.xml torocus-common/
COPY torocus-persistent/pom.xml torocus-persistent/
COPY torocus-service/pom.xml torocus-service/
COPY torocus-operator-app/pom.xml torocus-operator-app/
COPY torocus-operator-admin/pom.xml torocus-operator-admin/
COPY torocus-starter-app/pom.xml torocus-starter-app/
COPY torocus-starter-admin/pom.xml torocus-starter-admin/
COPY torocus-starter-bsc/pom.xml torocus-starter-bsc/
COPY torocus-magician/pom.xml torocus-magician/
COPY torocus-chat-service/pom.xml torocus-chat-service/

# Download dependencies (cache layer)
RUN ./mvnw dependency:go-offline -B || true

# Copy source code
COPY torocus-common/src torocus-common/src
COPY torocus-persistent/src torocus-persistent/src
COPY torocus-service/src torocus-service/src
COPY torocus-operator-app/src torocus-operator-app/src
COPY torocus-operator-app/lib torocus-operator-app/lib
COPY torocus-starter-app/src torocus-starter-app/src

# Build application
RUN ./mvnw clean package -DskipTests -B -pl torocus-starter-app -am

# Runtime stage - use distroless for security
FROM gcr.io/distroless/java17-debian11:nonroot

WORKDIR /app

# Copy built JAR from builder
COPY --from=builder /build/torocus-starter-app/target/torocus-starter-app.jar app.jar

# Create app directory
USER nonroot:nonroot

# Expose port
EXPOSE 9001

# Health check (using wget from distroless)
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD ["/busybox/sh", "-c", "wget --no-verbose --tries=1 --spider http://localhost:9001/actuator/health || exit 1"]

# Run application
ENTRYPOINT ["java", "-Xmx2g", "-Xms1g", "-XX:+UseG1GC", "-XX:+UseStringDeduplication", "-jar", "app.jar"]

FROM openjdk:11-jre-slim

WORKDIR /app

# Copy the built binary
COPY bazel-bin/src/main/kotlin/com/example/demo/main.jar app.jar

# Create non-root user
RUN addgroup --system appgroup && adduser --system --group appuser
RUN chown -R appuser:appgroup /app
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
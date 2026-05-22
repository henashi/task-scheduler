FROM eclipse-temurin:17-jdk

WORKDIR /app

# Install git for repository management
RUN apt-get update && apt-get install -y --no-install-recommends git && \
    rm -rf /var/lib/apt/lists/*

# Copy project source code
COPY pom.xml .
COPY src ./src

# Build the project
RUN mvn clean package -DskipTests

# Initialize git repository in /app
RUN git init && \
    git add -A && \
    git commit -m "Initial commit: Task Scheduler Application"

# Self-check script
RUN echo '#!/bin/bash' > /self-check.sh && \
    echo 'set -e' >> /self-check.sh && \
    echo 'echo "=== Self-Check Starting ==="' >> /self-check.sh && \
    echo '' >> /self-check.sh && \
    echo '# Check 1: Working directory is /app' >> /self-check.sh && \
    echo 'if [ "$(pwd)" = "/app" ]; then echo "[PASS] Working directory is /app"; else echo "[FAIL] Working directory is not /app"; exit 1; fi' >> /self-check.sh && \
    echo '' >> /self-check.sh && \
    echo '# Check 2: Code exists in /app' >> /self-check.sh && \
    echo 'if [ -f "/app/pom.xml" ] && [ -d "/app/src" ]; then echo "[PASS] Task-related code exists in /app"; else echo "[FAIL] Code not found in /app"; exit 1; fi' >> /self-check.sh && \
    echo '' >> /self-check.sh && \
    echo '# Check 3: Git repository initialized' >> /self-check.sh && \
    echo 'if [ -d "/app/.git" ]; then echo "[PASS] Git repository initialized"; else echo "[FAIL] Git repository not initialized"; exit 1; fi' >> /self-check.sh && \
    echo '' >> /self-check.sh && \
    echo '# Check 4: JAR file built' >> /self-check.sh && \
    echo 'if ls /app/target/*.jar 1> /dev/null 2>&1; then echo "[PASS] Application JAR built successfully"; else echo "[FAIL] Application JAR not found"; exit 1; fi' >> /self-check.sh && \
    echo '' >> /self-check.sh && \
    echo 'echo "=== All Self-Checks Passed ==="' >> /self-check.sh && \
    chmod +x /self-check.sh

# Run self-check
RUN /self-check.sh

# Run the application
ENTRYPOINT ["java", "-jar", "target/task-scheduler-1.0.0.jar"]

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/server-*.jar app.jar

# Expose the internal port the server uses
EXPOSE 8080

# Server reads PORT and NAME env vars
CMD ["sh", "-c", "java -Dserver.address=${SERVER_ADDRESS:-0.0.0.0} -Dserver.port=${PORT:-8080} -jar app.jar"]

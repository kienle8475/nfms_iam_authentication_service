#!/bin/bash

echo "🚀 Starting IAM Authentication Service without ELK Stack..."

# Create logs directory
echo "📁 Creating logs directory..."
mkdir -p logs

# Set environment variables for no-ELK mode
export SPRING_PROFILES_ACTIVE=dev-noelk
export LOGGING_LOGSTASH_ENABLED=false

# Start the application
echo "🔧 Starting Spring Boot application..."
echo "📊 Logging will be available in:"
echo "   - Console output"
echo "   - logs/iam-auth-service.log"
echo "   - logs/iam-auth-service-error.log"
echo ""
echo "🔍 Health check: http://localhost:8080/actuator/health"
echo "📈 Metrics: http://localhost:8080/actuator/metrics"
echo "📝 Loggers: http://localhost:8080/actuator/loggers"
echo ""

# Run the application
./mvnw spring-boot:run 
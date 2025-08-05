#!/bin/bash

echo "🚀 Starting IAM Authentication Service Logging Infrastructure..."

# Create necessary directories
echo "📁 Creating directories..."
mkdir -p logs
mkdir -p logstash/config
mkdir -p logstash/pipeline
mkdir -p prometheus
mkdir -p grafana/provisioning/datasources
mkdir -p grafana/provisioning/dashboards
mkdir -p grafana/dashboards

# Start ELK Stack and Grafana
echo "🐳 Starting Docker containers..."
docker-compose -f docker-compose.logging.yml up -d

# Wait for services to be ready
echo "⏳ Waiting for services to be ready..."
sleep 30

# Check if services are running
echo "🔍 Checking service status..."
docker-compose -f docker-compose.logging.yml ps

echo "✅ Logging infrastructure started successfully!"
echo ""
echo "📊 Access URLs:"
echo "   - Kibana: http://localhost:5601"
echo "   - Grafana: http://localhost:3000 (admin/admin)"
echo "   - Elasticsearch: http://localhost:9200"
echo "   - Prometheus: http://localhost:9090"
echo ""
echo "📝 Next steps:"
echo "   1. Start your Spring Boot application"
echo "   2. Import dashboard in Grafana"
echo "   3. Configure alerts if needed" 
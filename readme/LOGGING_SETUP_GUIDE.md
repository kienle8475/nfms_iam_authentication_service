# Hướng dẫn triển khai Logging với Grafana

## 🎯 **Tổng quan**

Hệ thống logging được thiết kế với kiến trúc ELK Stack + Grafana để monitoring và visualization logs của IAM Authentication Service.

### **Kiến trúc hệ thống:**

```
Spring Boot App → Logback → Logstash → Elasticsearch → Kibana/Grafana
                    ↓
                File/Console
```

## 🚀 **Bước 1: Cài đặt dependencies**

### **1.1 Thêm dependencies vào pom.xml**

```xml
<!-- Logging Dependencies -->
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>7.4</version>
</dependency>

<!-- Micrometer for metrics -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

### **1.2 Cấu hình Logback**

File: `src/main/resources/logback-spring.xml`

- Console logging với JSON format
- File logging với rotation
- Logstash TCP appender
- Error file riêng biệt

## 🐳 **Bước 2: Khởi động Infrastructure**

### **2.1 Chạy script khởi động**

```bash
chmod +x start-logging.sh
./start-logging.sh
```

### **2.2 Kiểm tra services**

```bash
docker-compose -f docker-compose.logging.yml ps
```

## 📊 **Bước 3: Truy cập các services**

| Service           | URL                   | Credentials |
| ----------------- | --------------------- | ----------- |
| **Kibana**        | http://localhost:5601 | -           |
| **Grafana**       | http://localhost:3000 | admin/admin |
| **Elasticsearch** | http://localhost:9200 | -           |
| **Prometheus**    | http://localhost:9090 | -           |

## 🔧 **Bước 4: Cấu hình ứng dụng**

### **4.1 Cấu hình application.yml**

```yaml
# Logging Configuration
logging:
  level:
    root: INFO
    com.nexts.global.nexts_field_management_system.iam_authentication_service: DEBUG

# Management endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,loggers
  prometheus:
    metrics:
      export:
        enabled: true
```

### **4.2 Sử dụng LoggingService**

```java
@Autowired
private LoggingService loggingService;

// Log authentication event
loggingService.logAuthenticationEvent("LOGIN", "user@example.com", true, "Login successful");

// Log business event
loggingService.logBusinessEvent("USER_CREATED", "User", "123", "New user registered");

// Log security event
loggingService.logSecurityEvent("FAILED_LOGIN", "Invalid credentials", "MEDIUM");
```

## 📈 **Bước 5: Dashboard và Monitoring**

### **5.1 Import Dashboard vào Grafana**

1. Truy cập Grafana: http://localhost:3000
2. Login với admin/admin
3. Import dashboard từ file: `grafana/dashboards/iam-auth-service-dashboard.json`

### **5.2 Các metrics được monitoring**

- **Request Rate**: Số lượng requests/phút
- **Error Rate**: Tỷ lệ lỗi
- **Response Time**: Thời gian phản hồi trung bình
- **Authentication Events**: Các sự kiện xác thực
- **Security Events**: Các sự kiện bảo mật

## 🔍 **Bước 6: Tìm kiếm và phân tích logs**

### **6.1 Kibana Discover**

1. Truy cập Kibana: http://localhost:5601
2. Vào Discover
3. Chọn index pattern: `iam-auth-service-*`
4. Tìm kiếm logs theo:
   - Timestamp
   - Log level
   - Service name
   - Request ID
   - User ID

### **6.2 Elasticsearch Queries**

```json
// Tìm tất cả errors
{
  "query": {
    "bool": {
      "must": [
        {"match": {"service": "iam-authentication-service"}},
        {"match": {"level": "ERROR"}}
      ]
    }
  }
}

// Tìm authentication events
{
  "query": {
    "bool": {
      "must": [
        {"match": {"service": "iam-authentication-service"}},
        {"match": {"message": "Authentication event"}}
      ]
    }
  }
}
```

## 🚨 **Bước 7: Cấu hình Alerts**

### **7.1 Grafana Alerts**

1. Tạo alert rules trong Grafana
2. Cấu hình notification channels (Email, Slack, etc.)
3. Set thresholds cho:
   - Error rate > 5%
   - Response time > 1000ms
   - Failed authentication > 10/min

### **7.2 Alert Rules Example**

```yaml
# High Error Rate
- alert: HighErrorRate
  expr: rate(http_requests_total{status=~"5.."}[5m]) > 0.1
  for: 2m
  labels:
    severity: warning
  annotations:
    summary: "High error rate detected"
    description: "Error rate is {{ $value }} errors per second"

# High Response Time
- alert: HighResponseTime
  expr: histogram_quantile(0.95, rate(http_request_duration_seconds_bucket[5m])) > 1
  for: 2m
  labels:
    severity: warning
  annotations:
    summary: "High response time detected"
    description: "95th percentile response time is {{ $value }}s"
```

## 📝 **Bước 8: Best Practices**

### **8.1 Logging Guidelines**

- ✅ Sử dụng structured logging với JSON format
- ✅ Include request ID trong tất cả logs
- ✅ Log user context khi có thể
- ✅ Sử dụng appropriate log levels
- ✅ Avoid logging sensitive data

### **8.2 Performance Monitoring**

- ✅ Monitor JVM metrics
- ✅ Track database query performance
- ✅ Monitor external service calls
- ✅ Set up health checks

### **8.3 Security Monitoring**

- ✅ Log authentication attempts
- ✅ Monitor failed logins
- ✅ Track suspicious activities
- ✅ Alert on security events

## 🛠 **Troubleshooting**

### **Common Issues**

#### **1. Logstash không nhận được logs**

```bash
# Kiểm tra Logstash status
docker-compose -f docker-compose.logging.yml logs logstash

# Kiểm tra port 5000
netstat -an | grep 5000
```

#### **2. Elasticsearch không khởi động**

```bash
# Kiểm tra memory
docker stats elasticsearch

# Kiểm tra logs
docker-compose -f docker-compose.logging.yml logs elasticsearch
```

#### **3. Grafana không kết nối được Elasticsearch**

- Kiểm tra network connectivity
- Verify datasource configuration
- Check Elasticsearch health: http://localhost:9200/\_cluster/health

## 📚 **Tài liệu tham khảo**

- [ELK Stack Documentation](https://www.elastic.co/guide/index.html)
- [Grafana Documentation](https://grafana.com/docs/)
- [Logback Documentation](https://logback.qos.ch/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)

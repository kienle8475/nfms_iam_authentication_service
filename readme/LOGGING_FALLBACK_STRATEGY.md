# Chiến lược Fallback khi không có ELK Stack

## 🎯 **Tổng quan**

Hệ thống được thiết kế để hoạt động bình thường ngay cả khi không kết nối được với ELK Stack và Grafana. Tất cả các tính năng logging đều có fallback mechanism.

## ✅ **Đảm bảo tính ổn định**

### **1. Logging Fallback Levels**

| Level        | Fallback Method     | Description                                |
| ------------ | ------------------- | ------------------------------------------ |
| **Console**  | ✅ Always available | Logs xuất ra console                       |
| **File**     | ✅ Always available | Logs lưu vào file với rotation             |
| **Logstash** | ⚠️ Optional         | Fallback to console nếu không kết nối được |
| **Grafana**  | ⚠️ Optional         | Chỉ dùng để visualization                  |

### **2. Các trường hợp hoạt động**

#### **✅ Trường hợp 1: Không có ELK Stack**

- Ứng dụng chạy bình thường
- Logs xuất ra console và file
- Tất cả API endpoints hoạt động
- Authentication/Authorization hoạt động

#### **✅ Trường hợp 2: ELK Stack bị lỗi**

- Ứng dụng tiếp tục chạy
- Logs fallback về console/file
- Không ảnh hưởng đến business logic

#### **✅ Trường hợp 3: Logging system bị lỗi**

- Ứng dụng vẫn hoạt động
- Fallback về System.err.println
- Không crash application

## 🚀 **Cách khởi động không có ELK**

### **1. Development Environment**

```bash
# Sử dụng profile dev-noelk
chmod +x start-app-noelk.sh
./start-app-noelk.sh
```

### **2. Production Environment**

```bash
# Sử dụng profile prod-noelk
java -jar app.jar --spring.profiles.active=prod-noelk
```

### **3. Environment Variables**

```bash
export SPRING_PROFILES_ACTIVE=dev-noelk
export LOGGING_LOGSTASH_ENABLED=false
./mvnw spring-boot:run
```

## 📊 **Logging Output khi không có ELK**

### **1. Console Output**

```
2024-01-15 10:30:00 [http-nio-8080-exec-1] INFO  c.n.g.n.i.s.LoggingService - Request started - POST /api/v1/auth/login
2024-01-15 10:30:01 [http-nio-8080-exec-1] INFO  c.n.g.n.i.s.LoggingService - Authentication event - Event: LOGIN, Email: user@example.com, Success: true, Details: Login successful
2024-01-15 10:30:01 [http-nio-8080-exec-1] INFO  c.n.g.n.i.s.LoggingService - Request completed - Status: 200, Response Time: 150ms
```

### **2. File Output**

- **Main logs**: `logs/iam-auth-service.log`
- **Error logs**: `logs/iam-auth-service-error.log`
- **Rotation**: Tự động theo ngày và kích thước

### **3. Fallback Output (nếu logging system lỗi)**

```
AUTH_EVENT: LOGIN | user@example.com | true | Login successful
BUSINESS_EVENT: USER_CREATED | User | 123 | New user registered
SECURITY_EVENT: FAILED_LOGIN | Invalid credentials | MEDIUM
```

## 🔧 **Cấu hình Profiles**

### **1. Development với ELK**

```yaml
spring:
  profiles:
    active: dev
```

### **2. Development không có ELK**

```yaml
spring:
  profiles:
    active: dev-noelk
```

### **3. Production với ELK**

```yaml
spring:
  profiles:
    active: prod
```

### **4. Production không có ELK**

```yaml
spring:
  profiles:
    active: prod-noelk
```

## 📈 **Monitoring khi không có ELK**

### **1. Health Check**

```bash
curl http://localhost:8080/actuator/health
```

### **2. Application Info**

```bash
curl http://localhost:8080/actuator/info
```

### **3. Loggers Management**

```bash
# Xem loggers
curl http://localhost:8080/actuator/loggers

# Thay đổi log level
curl -X POST http://localhost:8080/actuator/loggers/com.nexts.global.nexts_field_management_system.iam_authentication_service \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'
```

### **4. Metrics (nếu có Micrometer)**

```bash
curl http://localhost:8080/actuator/metrics
```

## 🛠 **Troubleshooting**

### **1. Kiểm tra logs**

```bash
# Xem logs real-time
tail -f logs/iam-auth-service.log

# Xem error logs
tail -f logs/iam-auth-service-error.log

# Tìm kiếm trong logs
grep "ERROR" logs/iam-auth-service.log
grep "Authentication event" logs/iam-auth-service.log
```

### **2. Kiểm tra application status**

```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info
```

### **3. Kiểm tra disk space**

```bash
# Kiểm tra dung lượng logs
du -sh logs/

# Xóa logs cũ nếu cần
find logs/ -name "*.log" -mtime +30 -delete
```

## 📝 **Best Practices**

### **1. Production Deployment**

- ✅ Sử dụng `prod-noelk` profile nếu không có ELK
- ✅ Monitor disk space cho logs
- ✅ Set up log rotation
- ✅ Configure appropriate log levels

### **2. Development**

- ✅ Sử dụng `dev-noelk` profile cho local development
- ✅ Logs xuất ra console để dễ debug
- ✅ Có thể enable/disable logging features

### **3. Logging Guidelines**

- ✅ Không log sensitive data
- ✅ Sử dụng appropriate log levels
- ✅ Include context information
- ✅ Handle logging exceptions gracefully

## 🔄 **Migration từ ELK sang No-ELK**

### **1. Thay đổi profile**

```bash
# Từ
export SPRING_PROFILES_ACTIVE=dev

# Thành
export SPRING_PROFILES_ACTIVE=dev-noelk
```

### **2. Update application.yml**

```yaml
# Disable Logstash
logging.logstash:
  enabled: false

# Disable Prometheus
management.metrics.export.prometheus.enabled: false
```

### **3. Verify functionality**

```bash
# Kiểm tra logs
tail -f logs/iam-auth-service.log

# Kiểm tra health
curl http://localhost:8080/actuator/health

# Test API endpoints
curl http://localhost:8080/api/v1/auth/health
```

## 📚 **Tài liệu tham khảo**

- [Spring Boot Logging](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.logging)
- [Logback Configuration](https://logback.qos.ch/manual/configuration.html)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)

# Hướng dẫn chạy ứng dụng IAM Authentication Service

## Các cách chạy ứng dụng với profile DEV

### Cách 1: Sử dụng script (Khuyến nghị)

**Trên Windows:**

```bash
# Chạy file batch
run-dev.bat

# Hoặc double-click vào file run-dev.bat
```

**Trên Linux/Mac:**

```bash
# Cấp quyền thực thi
chmod +x run-dev.sh

# Chạy script
./run-dev.sh
```

### Cách 2: Sử dụng Maven command

```bash
# Chạy với profile dev
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Hoặc sử dụng environment variable
set SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

### Cách 3: Sử dụng Java command trực tiếp

```bash
# Compile trước
mvn clean compile

# Chạy với profile dev
java -Dspring.profiles.active=dev -jar target/iam-and-authentication-service-0.0.1-SNAPSHOT.jar
```

### Cách 4: Sử dụng IDE (IntelliJ IDEA, Eclipse, VS Code)

1. **IntelliJ IDEA:**

   - Mở Run Configuration
   - Thêm VM Options: `-Dspring.profiles.active=dev`
   - Hoặc thêm Environment Variables: `SPRING_PROFILES_ACTIVE=dev`

2. **Eclipse:**

   - Run Configuration → Arguments → VM Arguments
   - Thêm: `-Dspring.profiles.active=dev`

3. **VS Code:**
   - Tạo launch.json với cấu hình:
   ```json
   {
     "type": "java",
     "name": "Launch with Dev Profile",
     "request": "launch",
     "mainClass": "com.nexts.global.nexts_field_management_system.iam_authentication_service.IamAndAuthenticationServiceApplication",
     "vmArgs": "-Dspring.profiles.active=dev"
   }
   ```

## Các profile có sẵn

### 1. **dev** (Development)

- File: `application-dev.yml`
- Tính năng:
  - Logging chi tiết (DEBUG level)
  - Database connection check
  - Flyway migration logs
  - HikariCP connection pool logs
  - Actuator endpoints enabled

### 2. **default** (Production)

- File: `application.yml`
- Tính năng:
  - Logging cơ bản (INFO level)
  - Cấu hình production

## Kiểm tra profile đang chạy

### 1. Xem logs khi khởi động

```
2025-08-02 22:15:30 [main] INFO  org.springframework.boot.SpringApplication - The following profiles are active: dev
```

### 2. Truy cập Actuator endpoint

```
GET http://localhost:8080/actuator/env
```

### 3. Kiểm tra trong logs

```
=== Database Connection Check ===
Database URL: jdbc:postgresql://localhost:5432/iam_db
Current Schema: iam
=== Database Connection Check Completed ===
```

## Troubleshooting

### Lỗi "Profile not found"

- Kiểm tra file `application-dev.yml` tồn tại
- Kiểm tra cấu hình profile trong command line

### Lỗi "Port already in use"

```bash
# Kiểm tra process đang sử dụng port 8080
netstat -ano | findstr :8080

# Kill process
taskkill /PID <process_id> /F
```

### Lỗi "Database connection failed"

- Chạy script setup database trước: `setup_database.sql`
- Kiểm tra PostgreSQL service đang chạy
- Kiểm tra credentials trong `application-dev.yml`

## Cấu hình nâng cao

### Thay đổi port

```bash
# Sử dụng environment variable
set SERVER_PORT=8081
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Hoặc trong application-dev.yml
server:
  port: 8081
```

### Thay đổi database URL

```yaml
# Trong application-dev.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/iam_db?currentSchema=iam
```

### Bật/tắt logging

```yaml
# Trong application-dev.yml
logging:
  level:
    org.hibernate.SQL: DEBUG # Bật SQL logging
    org.flywaydb: DEBUG # Bật Flyway logging
```

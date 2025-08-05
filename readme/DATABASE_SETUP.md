# Database Setup Guide - IAM Authentication Service

## Vấn đề đã được khắc phục

### 1. Thiếu Flyway Dependencies

- **Vấn đề**: `pom.xml` thiếu dependencies cho Flyway
- **Giải pháp**: Đã thêm:
  ```xml
  <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-core</artifactId>
  </dependency>
  <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-database-postgresql</artifactId>
  </dependency>
  ```

### 2. Cấu hình HikariCP không đúng

- **Vấn đề**: `hikari.schema: iam, auth` không đúng format
- **Giải pháp**: Đã sửa thành:
  ```yaml
  datasource:
    url: jdbc:postgresql://localhost:5432/iam_db?currentSchema=iam
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  ```

### 3. Cấu hình Flyway thiếu

- **Vấn đề**: Thiếu `create-schemas: true` và `default-schema`
- **Giải pháp**: Đã thêm:
  ```yaml
  flyway:
    create-schemas: true
    default-schema: iam
  ```

## Hướng dẫn Setup Database

### Bước 1: Tạo Database và Schemas

Chạy script SQL để tạo database:

```bash
# Kết nối PostgreSQL với quyền superuser
psql -h localhost -U postgres

# Hoặc chạy file script
psql -h localhost -U postgres -f setup_database.sql
```

### Bước 2: Kiểm tra Database

```sql
-- Kiểm tra database đã tạo
\l

-- Kết nối vào database
\c iam_db

-- Kiểm tra schemas
\dn

-- Kiểm tra quyền
\du
```

### Bước 3: Chạy ứng dụng với profile dev

```bash
# Sử dụng profile development để có logging chi tiết
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Bước 4: Kiểm tra Flyway Migration

Truy cập endpoint để kiểm tra trạng thái Flyway:

```
GET http://localhost:8080/actuator/flyway
```

## Cấu hình Logging

File `application-dev.yml` đã được tạo với logging chi tiết:

- Hibernate SQL queries
- Flyway migration logs
- HikariCP connection pool logs
- Database connection check

## Troubleshooting

### Lỗi "Database undefined"

- Kiểm tra PostgreSQL service đang chạy
- Kiểm tra database `iam_db` đã được tạo
- Kiểm tra user `postgres` có quyền truy cập

### Lỗi "Schema not found"

- Chạy script `setup_database.sql` để tạo schemas
- Kiểm tra cấu hình `flyway.create-schemas: true`

### Lỗi "Connection refused"

- Kiểm tra PostgreSQL đang chạy trên port 5432
- Kiểm tra firewall settings
- Kiểm tra credentials trong `application.yml`

## Kiểm tra kết quả

Sau khi chạy ứng dụng, bạn sẽ thấy logs:

```
=== Database Connection Check ===
Database URL: jdbc:postgresql://localhost:5432/iam_db
Database Product Name: PostgreSQL
Database Product Version: 16.1
Current Schema: iam
Available schemas (iam, auth):
  - iam
  - auth
=== Database Connection Check Completed ===
```

Và Flyway sẽ tự động chạy migrations:

```
Flyway is handling the migration of schema "iam" to version 1
Flyway is handling the migration of schema "auth" to version 1
```

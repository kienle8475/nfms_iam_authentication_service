# API Response Standard

## Tổng quan

Hệ thống API response chuẩn được thiết kế để cung cấp một format nhất quán cho tất cả các API endpoints, bao gồm xử lý exception, error message, status, data và pagination.

## Cấu trúc Response

### ApiResponse<T>

```json
{
  "status": "SUCCESS|ERROR|WARNING",
  "statusCode": 200,
  "message": "Human readable message",
  "data": {},
  "errors": [],
  "errorDetails": {},
  "pagination": {},
  "metadata": {},
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/v1/auth/login"
}
```

### Các trường chính

- **status**: Trạng thái response (SUCCESS, ERROR, WARNING)
- **statusCode**: HTTP status code
- **message**: Thông báo mô tả kết quả
- **data**: Dữ liệu chính của response
- **errors**: Danh sách lỗi (cho validation errors)
- **errorDetails**: Chi tiết lỗi (cho debugging)
- **pagination**: Thông tin phân trang
- **metadata**: Thông tin bổ sung
- **timestamp**: Thời gian tạo response
- **path**: Đường dẫn API được gọi

## PaginationResponse

```json
{
  "currentPage": 1,
  "pageSize": 10,
  "totalItems": 100,
  "totalPages": 10,
  "hasNext": true,
  "hasPrevious": false,
  "nextPage": 2,
  "previousPage": null,
  "startIndex": 0,
  "endIndex": 9
}
```

## Cách sử dụng

### 1. Response thành công

```java
// Response đơn giản
return ResponseUtils.success(data, "Operation successful", request);

// Response với pagination
return ResponseUtils.success(data, "Data retrieved", pagination, request);

// Response với metadata
return ResponseUtils.success(data, "Data retrieved", metadata, request);

// Response tạo mới (201)
return ResponseUtils.created(data, "Resource created", request);
```

### 2. Response lỗi

```java
// Lỗi đơn giản
List<String> errors = Arrays.asList("Invalid email format");
return ResponseUtils.error("Validation failed", errors, HttpStatus.BAD_REQUEST, request);

// Lỗi với chi tiết
Map<String, Object> errorDetails = new HashMap<>();
errorDetails.put("field", "email");
errorDetails.put("value", "invalid-email");
return ResponseUtils.error("Validation failed", errors, errorDetails, HttpStatus.BAD_REQUEST, request);
```

### 3. Response cảnh báo

```java
return ResponseUtils.warning("Data retrieved with warnings", data, request);
```

### 4. Response không có nội dung

```java
return ResponseUtils.noContent("Resource deleted successfully", request);
```

## Exception Handling

### GlobalExceptionHandler

Hệ thống tự động xử lý các loại exception:

- **AuthenticationException**: 401 Unauthorized
- **BusinessException**: 400 Bad Request
- **MethodArgumentNotValidException**: 400 Bad Request (validation errors)
- **Exception**: 500 Internal Server Error

### Ví dụ Response lỗi

```json
{
  "status": "ERROR",
  "statusCode": 400,
  "message": "Validation Failed",
  "data": null,
  "errors": [
    "email: must be a well-formed email address",
    "password: must not be blank"
  ],
  "errorDetails": {
    "email": "must be a well-formed email address",
    "password": "must not be blank"
  },
  "pagination": null,
  "metadata": null,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/v1/auth/register"
}
```

## Ví dụ thực tế

### 1. Login thành công

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "email": "user@example.com",
      "name": "John Doe"
    }
  },
  "errors": null,
  "errorDetails": null,
  "pagination": null,
  "metadata": null,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/v1/auth/login"
}
```

### 2. Danh sách users với pagination

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Users retrieved successfully",
  "data": [
    {
      "id": 1,
      "email": "user1@example.com",
      "name": "User 1",
      "status": "ACTIVE"
    },
    {
      "id": 2,
      "email": "user2@example.com",
      "name": "User 2",
      "status": "ACTIVE"
    }
  ],
  "errors": null,
  "errorDetails": null,
  "pagination": {
    "currentPage": 1,
    "pageSize": 10,
    "totalItems": 100,
    "totalPages": 10,
    "hasNext": true,
    "hasPrevious": false,
    "nextPage": 2,
    "previousPage": null,
    "startIndex": 0,
    "endIndex": 9
  },
  "metadata": null,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/v1/users"
}
```

### 3. Statistics với metadata

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "User statistics retrieved successfully",
  "data": {
    "totalUsers": 100,
    "activeUsers": 85,
    "inactiveUsers": 15,
    "newUsersThisMonth": 10
  },
  "errors": null,
  "errorDetails": null,
  "pagination": null,
  "metadata": {
    "lastUpdated": "2024-01-15T12:00:00Z",
    "dataSource": "Database",
    "refreshInterval": "5 minutes"
  },
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/v1/users/statistics"
}
```

## Best Practices

1. **Luôn sử dụng ResponseUtils** thay vì tạo response thủ công
2. **Cung cấp message có ý nghĩa** cho người dùng
3. **Sử dụng pagination** cho danh sách dữ liệu lớn
4. **Thêm metadata** khi cần thông tin bổ sung
5. **Xử lý exception** thông qua GlobalExceptionHandler
6. **Logging** đầy đủ cho debugging

## Migration từ code cũ

### Trước

```java
return ResponseEntity.ok(data);
return ResponseEntity.status(HttpStatus.CREATED).body(data);
```

### Sau

```java
return ResponseUtils.success(data, "Operation successful", request);
return ResponseUtils.created(data, "Resource created", request);
```

## Testing

Để test API response, sử dụng các endpoint demo:

- `GET /api/v1/users` - Pagination demo
- `GET /api/v1/users/{id}` - Single resource demo
- `GET /api/v1/users/statistics` - Metadata demo
- `GET /api/v1/users/{id}/warning` - Warning demo
- `POST /api/v1/auth/login` - Error handling demo (với invalid data)

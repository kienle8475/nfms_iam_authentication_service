# Authentication API Documentation

## Tổng quan

Hệ thống Authentication API cung cấp các endpoint để quản lý xác thực người dùng với JWT tokens, bao gồm:

- **Register**: Đăng ký tài khoản mới
- **Login**: Đăng nhập và nhận access token
- **Refresh Token**: Làm mới access token
- **Verify Token**: Xác thực token
- **Logout**: Đăng xuất

## Base URL

```
http://localhost:8080/api/v1/auth
```

## Endpoints

### 1. Register User

**POST** `/register`

Đăng ký tài khoản người dùng mới.

#### Request Body

```json
{
  "email": "user@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phone": "+84123456789",
  "tenantCode": "nexts_global",
  "projectCode": "FSM_001"
}
```

#### Response (201 Created)

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "uuid-refresh-token",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "expiresAt": "2025-08-02T23:30:00",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "phone": "+84123456789",
    "isSuperAdmin": false,
    "status": "active"
  },
  "tenant": {
    "id": 1,
    "name": "NeXT Global",
    "code": "nexts_global",
    "displayName": "NeXT Global",
    "plan": "FREE",
    "status": "active"
  },
  "permissions": ["view_reports"],
  "roles": ["user"]
}
```

### 2. Login

**POST** `/login`

Đăng nhập và nhận access token.

#### Request Body

```json
{
  "email": "user@example.com",
  "password": "password123",
  "tenantCode": "nexts_global",
  "projectCode": "FSM_001"
}
```

#### Response (200 OK)

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "uuid-refresh-token",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "expiresAt": "2025-08-02T23:30:00",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "phone": "+84123456789",
    "isSuperAdmin": false,
    "status": "active"
  },
  "tenant": {
    "id": 1,
    "name": "NeXT Global",
    "code": "nexts_global",
    "displayName": "NeXT Global",
    "plan": "FREE",
    "status": "active"
  },
  "permissions": ["view_reports"],
  "roles": ["user"]
}
```

### 3. Refresh Token

**POST** `/refresh`

Làm mới access token bằng refresh token.

#### Request Body

```json
{
  "refreshToken": "uuid-refresh-token",
  "tenantCode": "nexts_global"
}
```

#### Response (200 OK)

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "new-uuid-refresh-token",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "expiresAt": "2025-08-02T23:30:00",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "phone": "+84123456789",
    "isSuperAdmin": false,
    "status": "active"
  },
  "tenant": {
    "id": 1,
    "name": "NeXT Global",
    "code": "nexts_global",
    "displayName": "NeXT Global",
    "plan": "FREE",
    "status": "active"
  },
  "permissions": ["view_reports"],
  "roles": ["user"]
}
```

### 4. Verify Token

**POST** `/verify`

Xác thực access token và trả về thông tin người dùng.

#### Request Body

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tenantCode": "nexts_global"
}
```

#### Response (200 OK)

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": null,
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "expiresAt": "2025-08-02T23:30:00",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "phone": "+84123456789",
    "isSuperAdmin": false,
    "status": "active"
  },
  "tenant": {
    "id": 1,
    "name": "NeXT Global",
    "code": "nexts_global",
    "displayName": "NeXT Global",
    "plan": "FREE",
    "status": "active"
  },
  "permissions": ["view_reports"],
  "roles": ["user"]
}
```

### 5. Logout

**POST** `/logout`

Đăng xuất và vô hiệu hóa refresh token.

#### Request Body

```json
{
  "refreshToken": "uuid-refresh-token"
}
```

#### Response (200 OK)

```json
{
  "message": "Logout successful"
}
```

### 6. Health Check

**GET** `/health`

Kiểm tra trạng thái service.

#### Response (200 OK)

```json
{
  "status": "UP",
  "service": "IAM Authentication Service",
  "timestamp": "2025-08-02T22:30:00"
}
```

## Error Responses

### Authentication Error (401)

```json
{
  "timestamp": "2025-08-02T22:30:00",
  "status": 401,
  "error": "Authentication Failed",
  "message": "Invalid email or password",
  "path": "/api/v1/auth"
}
```

### Business Error (400)

```json
{
  "timestamp": "2025-08-02T22:30:00",
  "status": 400,
  "error": "Business Rule Violation",
  "message": "User with this email already exists in this tenant",
  "path": "/api/v1/auth"
}
```

### Validation Error (400)

```json
{
  "timestamp": "2025-08-02T22:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request parameters",
  "details": {
    "email": "Invalid email format",
    "password": "Password must be at least 6 characters"
  },
  "path": "/api/v1/auth"
}
```

## Authentication Flow

### 1. Registration Flow

```
1. Client sends registration request
2. Server validates input
3. Server checks if user exists
4. Server creates user account
5. Server assigns default role
6. Server generates tokens
7. Server returns auth response
```

### 2. Login Flow

```
1. Client sends login request
2. Server validates credentials
3. Server checks user status
4. Server records login attempt
5. Server creates/updates session
6. Server generates tokens
7. Server returns auth response
```

### 3. Token Refresh Flow

```
1. Client sends refresh request
2. Server validates refresh token
3. Server checks session expiry
4. Server generates new tokens
5. Server updates session
6. Server returns auth response
```

## Security Features

### 1. JWT Token Security

- **Algorithm**: HS256
- **Access Token Expiry**: 1 hour
- **Refresh Token Expiry**: 24 hours
- **Token Claims**: userId, tenantId, tenantCode, email

### 2. Password Security

- **Hashing**: BCrypt
- **Minimum Length**: 6 characters
- **Validation**: Email format validation

### 3. Session Management

- **Refresh Token**: UUID-based
- **Session Tracking**: Device info, IP address
- **Login Attempts**: Success/failure logging

### 4. Multi-tenant Support

- **Tenant Isolation**: Users belong to specific tenants
- **Tenant Validation**: All requests validate tenant
- **Cross-tenant Protection**: Users cannot access other tenants

## Usage Examples

### cURL Examples

#### Register

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "fullName": "John Doe",
    "phone": "+84123456789",
    "tenantCode": "nexts_global"
  }'
```

#### Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "tenantCode": "nexts_global"
  }'
```

#### Use Access Token

```bash
curl -X GET http://localhost:8080/api/v1/protected-endpoint \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

#### Refresh Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "uuid-refresh-token",
    "tenantCode": "nexts_global"
  }'
```

### JavaScript Examples

#### Register

```javascript
const response = await fetch("/api/v1/auth/register", {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
  },
  body: JSON.stringify({
    email: "user@example.com",
    password: "password123",
    fullName: "John Doe",
    phone: "+84123456789",
    tenantCode: "nexts_global",
  }),
});

const authData = await response.json();
localStorage.setItem("accessToken", authData.accessToken);
localStorage.setItem("refreshToken", authData.refreshToken);
```

#### Login

```javascript
const response = await fetch("/api/v1/auth/login", {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
  },
  body: JSON.stringify({
    email: "user@example.com",
    password: "password123",
    tenantCode: "nexts_global",
  }),
});

const authData = await response.json();
localStorage.setItem("accessToken", authData.accessToken);
localStorage.setItem("refreshToken", authData.refreshToken);
```

## Configuration

### JWT Configuration

```yaml
jwt:
  secret: your-super-secret-jwt-key-here-make-it-long-enough-for-hs256-algorithm-at-least-256-bits
  access-token:
    expiration: 3600 # 1 hour in seconds
  refresh-token:
    expiration: 86400 # 24 hours in seconds
```

### Database Configuration

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/iam_db?currentSchema=iam
    username: postgres
    password: your-password
  flyway:
    enabled: true
    create-schemas: true
```

## Testing

### Sample Users

| Email             | Password    | Role    | Tenant       |
| ----------------- | ----------- | ------- | ------------ |
| root@nexts.com    | password123 | root    | nexts_global |
| admin@nexts.com   | password123 | admin   | nexts_global |
| manager@nexts.com | password123 | manager | nexts_global |
| user@nexts.com    | password123 | user    | nexts_global |

### Test Scenarios

1. **Successful Registration**
2. **Duplicate Email Registration**
3. **Successful Login**
4. **Invalid Credentials**
5. **Token Refresh**
6. **Token Verification**
7. **Logout**
8. **Multi-tenant Isolation**

## Troubleshooting

### Common Issues

1. **"Invalid email or password"**

   - Check email format
   - Verify password length
   - Ensure user exists in tenant

2. **"Token has expired"**

   - Use refresh token to get new access token
   - Check token expiration time

3. **"Tenant not found"**

   - Verify tenant code
   - Check tenant status

4. **"User account is inactive"**
   - Contact administrator
   - Check user status in database

### Debug Logs

Enable debug logging in `application-dev.yml`:

```yaml
logging:
  level:
    com.nexts: DEBUG
    org.springframework.security: DEBUG
```

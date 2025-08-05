# Tenant Registration API Documentation

## 🎯 **Tổng quan**

API cho phép đăng ký tenant thông qua email doanh nghiệp với xác thực mã code. Hệ thống hỗ trợ workflow đăng ký từ việc tạo registration, xác thực email, đến approval/rejection bởi system admin.

## 🔄 **Workflow đăng ký Tenant**

```
1. User đăng ký → PENDING_VERIFICATION
2. User xác thực email → VERIFIED
3. System Admin review → APPROVED/REJECTED
```

## 📋 **API Endpoints**

### **Public Endpoints (Không cần authentication)**

#### **1. Đăng ký Tenant**

```http
POST /api/v1/tenant-registration/register
```

**Request Body:**

```json
{
  "tenantName": "Acme Corporation",
  "tenantDomain": "acme.com",
  "description": "Software development company",
  "adminFirstName": "John",
  "adminLastName": "Doe",
  "adminEmail": "admin@acme.com",
  "adminPhone": "+1234567890",
  "companyName": "Acme Corporation",
  "companyAddress": "123 Business St",
  "companyCity": "New York",
  "companyState": "NY",
  "companyPostalCode": "10001",
  "companyCountry": "USA",
  "companyPhone": "+1234567890",
  "companyWebsite": "https://acme.com",
  "subscriptionPlan": "BASIC",
  "maxUsers": 10,
  "maxStorageGB": 10
}
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 201,
  "message": "Tenant registration created successfully",
  "data": {
    "registrationId": "REG-A1B2C3D4",
    "tenantName": "Acme Corporation",
    "tenantDomain": "acme.com",
    "adminEmail": "admin@acme.com",
    "status": "PENDING_VERIFICATION",
    "createdAt": "2024-01-15T10:30:00",
    "expiresAt": "2024-01-16T10:30:00",
    "message": "Registration created successfully. Please check your email for verification code."
  }
}
```

#### **2. Xác thực Email**

```http
POST /api/v1/tenant-registration/verify
```

**Request Body:**

```json
{
  "registrationId": "REG-A1B2C3D4",
  "verificationCode": "123456"
}
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Email verified successfully",
  "data": {
    "registrationId": "REG-A1B2C3D4",
    "tenantName": "Acme Corporation",
    "tenantDomain": "acme.com",
    "adminEmail": "admin@acme.com",
    "status": "VERIFIED",
    "createdAt": "2024-01-15T10:30:00",
    "expiresAt": "2024-01-22T10:30:00",
    "message": "Email verified successfully. Your registration is now pending admin approval."
  }
}
```

#### **3. Kiểm tra trạng thái đăng ký**

```http
GET /api/v1/tenant-registration/status/{registrationId}
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Registration status retrieved successfully",
  "data": {
    "registrationId": "REG-A1B2C3D4",
    "tenantName": "Acme Corporation",
    "tenantDomain": "acme.com",
    "adminEmail": "admin@acme.com",
    "adminName": "John Doe",
    "companyName": "Acme Corporation",
    "status": "VERIFIED",
    "subscriptionPlan": "BASIC",
    "maxUsers": 10,
    "maxStorageGB": 10,
    "createdAt": "2024-01-15T10:30:00",
    "verifiedAt": "2024-01-15T10:35:00",
    "expiresAt": "2024-01-22T10:30:00"
  }
}
```

#### **4. Gửi lại mã xác thực**

```http
POST /api/v1/tenant-registration/resend-verification/{registrationId}
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Verification code resent successfully",
  "data": {
    "registrationId": "REG-A1B2C3D4",
    "tenantName": "Acme Corporation",
    "tenantDomain": "acme.com",
    "adminEmail": "admin@acme.com",
    "status": "PENDING_VERIFICATION",
    "createdAt": "2024-01-15T10:30:00",
    "expiresAt": "2024-01-16T10:30:00",
    "message": "New verification code sent to your email."
  }
}
```

### **System Admin Endpoints (Cần role SYSTEM_ADMIN)**

#### **1. Lấy danh sách tất cả đăng ký**

```http
GET /api/v1/tenant-registration/admin/registrations?page=0&size=10
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Registrations retrieved successfully",
  "data": [
    {
      "registrationId": "REG-A1B2C3D4",
      "tenantName": "Acme Corporation",
      "tenantDomain": "acme.com",
      "adminEmail": "admin@acme.com",
      "adminName": "John Doe",
      "companyName": "Acme Corporation",
      "status": "VERIFIED",
      "subscriptionPlan": "BASIC",
      "maxUsers": 10,
      "maxStorageGB": 10,
      "createdAt": "2024-01-15T10:30:00",
      "verifiedAt": "2024-01-15T10:35:00",
      "expiresAt": "2024-01-22T10:30:00"
    }
  ],
  "pagination": {
    "currentPage": 1,
    "pageSize": 10,
    "totalItems": 1,
    "totalPages": 1,
    "hasNext": false,
    "hasPrevious": false
  }
}
```

#### **2. Lấy đăng ký theo trạng thái**

```http
GET /api/v1/tenant-registration/admin/registrations/status/VERIFIED?page=0&size=10
```

#### **3. Lấy đăng ký cần review**

```http
GET /api/v1/tenant-registration/admin/registrations/review
```

#### **4. Approve đăng ký**

```http
POST /api/v1/tenant-registration/admin/registrations/{registrationId}/approve?adminNotes=Approved&approvedBy=admin@system.com
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Registration approved successfully",
  "data": {
    "registrationId": "REG-A1B2C3D4",
    "tenantName": "Acme Corporation",
    "tenantDomain": "acme.com",
    "adminEmail": "admin@acme.com",
    "status": "APPROVED",
    "createdAt": "2024-01-15T10:30:00",
    "expiresAt": "2024-01-22T10:30:00",
    "message": "Registration approved successfully."
  }
}
```

#### **5. Reject đăng ký**

```http
POST /api/v1/tenant-registration/admin/registrations/{registrationId}/reject?rejectionReason=Invalid business information&rejectedBy=admin@system.com
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Registration rejected successfully",
  "data": {
    "registrationId": "REG-A1B2C3D4",
    "tenantName": "Acme Corporation",
    "tenantDomain": "acme.com",
    "adminEmail": "admin@acme.com",
    "status": "REJECTED",
    "createdAt": "2024-01-15T10:30:00",
    "expiresAt": "2024-01-22T10:30:00",
    "message": "Registration rejected: Invalid business information"
  }
}
```

#### **6. Lấy thống kê đăng ký**

```http
GET /api/v1/tenant-registration/admin/statistics
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Registration statistics retrieved successfully",
  "data": {
    "totalRegistrations": 10,
    "pendingVerification": 3,
    "verified": 2,
    "approved": 4,
    "rejected": 1,
    "expired": 0
  }
}
```

#### **7. Cleanup đăng ký hết hạn**

```http
POST /api/v1/tenant-registration/admin/cleanup
```

**Response:**

```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Cleanup completed successfully",
  "data": {
    "message": "Expired registrations cleaned up successfully"
  }
}
```

## 📊 **Trạng thái đăng ký**

| Status                 | Description                   | Thời gian hết hạn |
| ---------------------- | ----------------------------- | ----------------- |
| `PENDING_VERIFICATION` | Chờ xác thực email            | 24 giờ            |
| `VERIFIED`             | Đã xác thực, chờ admin review | 7 ngày            |
| `APPROVED`             | Đã được approve               | Không hết hạn     |
| `REJECTED`             | Đã bị reject                  | Không hết hạn     |
| `EXPIRED`              | Hết hạn                       | -                 |

## 🔐 **Security & Validation**

### **Validation Rules:**

- **Tenant Domain**: Phải là domain hợp lệ và unique
- **Admin Email**: Phải là email hợp lệ và unique
- **Verification Code**: 6 chữ số
- **Phone**: Format quốc tế (+1234567890)
- **Subscription Plan**: BASIC, PREMIUM, ENTERPRISE

### **Rate Limiting:**

- Tối đa 5 lần thử verification code
- Tối đa 3 lần resend verification code trong 1 giờ

### **Authorization:**

- Public endpoints: Không cần authentication
- Admin endpoints: Cần role `SYSTEM_ADMIN`

## 📧 **Email Templates**

### **Verification Email:**

```
Subject: Verify Your Tenant Registration

Hello {firstName},

Thank you for registering your tenant. Please use the following verification code to complete your registration:

Registration ID: {registrationId}
Verification Code: {verificationCode}

This code will expire in 24 hours.

If you didn't request this registration, please ignore this email.

Best regards,
IAM Authentication Service Team
```

### **Approval Email:**

```
Subject: Your Tenant Registration Has Been Approved

Hello {firstName},

Congratulations! Your tenant registration for "{tenantName}" has been approved.

Tenant Domain: {tenantDomain}

You can now access your tenant portal and start using the system.

If you have any questions, please contact our support team.

Best regards,
IAM Authentication Service Team
```

### **Rejection Email:**

```
Subject: Your Tenant Registration Has Been Rejected

Hello {firstName},

We regret to inform you that your tenant registration for "{tenantName}" has been rejected.

Reason: {rejectionReason}

If you believe this is an error or would like to provide additional information,
please contact our support team.

Best regards,
IAM Authentication Service Team
```

## 🛠 **Error Handling**

### **Common Error Responses:**

#### **400 - Bad Request**

```json
{
  "status": "ERROR",
  "statusCode": 400,
  "message": "Validation failed",
  "errors": [
    "Tenant domain already exists: acme.com",
    "Admin email already registered: admin@acme.com"
  ]
}
```

#### **404 - Not Found**

```json
{
  "status": "ERROR",
  "statusCode": 404,
  "message": "Registration not found: REG-INVALID"
}
```

#### **403 - Forbidden**

```json
{
  "status": "ERROR",
  "statusCode": 403,
  "message": "Access denied. Required role: SYSTEM_ADMIN"
}
```

#### **409 - Conflict**

```json
{
  "status": "ERROR",
  "statusCode": 409,
  "message": "Too many verification attempts. Registration rejected."
}
```

## 📝 **Best Practices**

### **1. Client Implementation:**

- Lưu `registrationId` sau khi đăng ký thành công
- Hiển thị countdown timer cho verification code
- Implement retry logic cho verification
- Show appropriate error messages

### **2. Admin Dashboard:**

- Filter registrations theo status
- Sort theo thời gian tạo/verify
- Bulk actions cho approve/reject
- Export data cho reporting

### **3. Monitoring:**

- Track registration success rate
- Monitor email delivery
- Alert on high rejection rate
- Monitor system performance

## 🔄 **Testing**

### **Test Cases:**

1. **Happy Path:**

   - Register → Verify → Approve

2. **Error Scenarios:**

   - Invalid domain format
   - Duplicate email/domain
   - Expired verification code
   - Too many verification attempts
   - Invalid admin role

3. **Edge Cases:**
   - Concurrent registrations
   - Network timeouts
   - Email delivery failures
   - Database connection issues

### **Test Data:**

```json
{
  "tenantName": "Test Company",
  "tenantDomain": "test-company.com",
  "adminEmail": "admin@test-company.com",
  "adminFirstName": "Test",
  "adminLastName": "Admin",
  "adminPhone": "+1234567890",
  "companyName": "Test Company Inc"
}
```

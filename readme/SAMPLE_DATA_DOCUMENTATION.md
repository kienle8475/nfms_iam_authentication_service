# Sample Data Documentation - V2 Migration

## Tổng quan

File `V2__seed_plans_root_user.sql` chứa dữ liệu sample cho hệ thống IAM Authentication Service, bao gồm:

## 1. Plans (Gói dịch vụ)

| Code  | Name       | Price       | Max Users | Max Admins | Max Projects | Trial |
| ----- | ---------- | ----------- | --------- | ---------- | ------------ | ----- |
| free  | Free Plan  | 0 VND       | 3         | 1          | 1            | Yes   |
| basic | Basic Plan | 50,000 VND  | 10        | 2          | 5            | No    |
| pro   | Pro Plan   | 150,000 VND | 50        | 5          | 20           | No    |

## 2. Tenant (Tổ chức)

| ID  | Name        | Code         | Display Name            | Plan | Status |
| --- | ----------- | ------------ | ----------------------- | ---- | ------ |
| 1   | NeXT Global | nexts_global | NeXT Global Corporation | FREE | active |

## 3. Permissions (Quyền hạn)

| Code            | Description          | Display Name         |
| --------------- | -------------------- | -------------------- |
| manage_users    | Quản lý người dùng   | Quản lý người dùng   |
| manage_roles    | Quản lý vai trò      | Quản lý vai trò      |
| view_audit_log  | Xem nhật ký hệ thống | Xem nhật ký hệ thống |
| manage_projects | Quản lý dự án        | Quản lý dự án        |
| manage_staff    | Quản lý nhân viên    | Quản lý nhân viên    |
| view_reports    | Xem báo cáo          | Xem báo cáo          |
| manage_settings | Quản lý cài đặt      | Quản lý cài đặt      |
| manage_api_keys | Quản lý API keys     | Quản lý API keys     |

## 4. Roles (Vai trò)

| Name    | Description                | Global | Permissions                                                                                               |
| ------- | -------------------------- | ------ | --------------------------------------------------------------------------------------------------------- |
| root    | Root role for system admin | Yes    | Tất cả permissions                                                                                        |
| admin   | Administrator role         | Yes    | manage_users, manage_roles, manage_projects, manage_staff, view_reports, manage_settings, manage_api_keys |
| manager | Project manager role       | No     | manage_projects, manage_staff, view_reports                                                               |
| user    | Regular user role          | No     | view_reports                                                                                              |
| viewer  | Read-only user role        | No     | view_reports                                                                                              |

## 5. Users (Người dùng)

| Email             | Full Name            | Phone        | Role    | Super Admin | Status |
| ----------------- | -------------------- | ------------ | ------- | ----------- | ------ |
| root@nexts.com    | System Root          | +84123456789 | root    | Yes         | active |
| admin@nexts.com   | System Administrator | +84123456790 | admin   | No          | active |
| manager@nexts.com | Project Manager      | +84123456791 | manager | No          | active |
| user@nexts.com    | Regular User         | +84123456792 | user    | No          | active |

**Password cho tất cả users:** `$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a` (BCrypt hash)

## 6. Projects (Dự án)

| Name                     | Code    | Client      | App Name        | Status |
| ------------------------ | ------- | ----------- | --------------- | ------ |
| Field Service Management | FSM_001 | NeXT Global | FSM App         | active |
| Customer Portal          | CP_001  | NeXT Global | Customer Portal | active |
| Admin Dashboard          | AD_001  | NeXT Global | Admin Dashboard | active |

## 7. User Role Assignments

| User              | Role    | Project | Scope          |
| ----------------- | ------- | ------- | -------------- |
| root@nexts.com    | root    | NULL    | Global         |
| admin@nexts.com   | admin   | NULL    | Global         |
| manager@nexts.com | manager | FSM_001 | Project-scoped |
| user@nexts.com    | user    | CP_001  | Project-scoped |

## 8. Staff Users (Nhân viên)

| Username | Phone        | User Type       | Status |
| -------- | ------------ | --------------- | ------ |
| staff001 | +84123456793 | admin_created   | active |
| staff002 | +84123456794 | admin_created   | active |
| staff003 | +84123456795 | self_registered | active |

## 9. Staff Profiles (Hồ sơ nhân viên)

| Full Name    | Email                | Date of Birth | Gender | Address           | Status |
| ------------ | -------------------- | ------------- | ------ | ----------------- | ------ |
| Nguyễn Văn A | nguyenvana@nexts.com | 1990-01-15    | male   | Hà Nội, Việt Nam  | active |
| Trần Thị B   | tranthib@nexts.com   | 1992-05-20    | female | TP.HCM, Việt Nam  | active |
| Lê Văn C     | levanc@nexts.com     | 1988-12-10    | male   | Đà Nẵng, Việt Nam | active |

## 10. Staff Project Assignments

| Staff    | Project | Role             | Status |
| -------- | ------- | ---------------- | ------ |
| staff001 | FSM_001 | Field Technician | active |
| staff002 | FSM_001 | Supervisor       | active |
| staff003 | CP_001  | Support Staff    | active |

## 11. API Keys

| Name                    | Scopes      | Expires  | Status |
| ----------------------- | ----------- | -------- | ------ |
| FSM API Key             | read, write | 1 year   | active |
| Customer Portal API Key | read        | 6 months | active |

## 12. Audit Logs

| Action          | Resource Type | Resource ID | Actor          |
| --------------- | ------------- | ----------- | -------------- |
| USER_CREATED    | user          | 2           | root@nexts.com |
| PROJECT_CREATED | project       | 1           | root@nexts.com |
| ROLE_ASSIGNED   | user_role     | 1           | root@nexts.com |

## Cách sử dụng

### 1. Đăng nhập với tài khoản root

```
Email: root@nexts.com
Password: (BCrypt hash đã được tạo)
```

### 2. Test các role khác nhau

- **Admin:** admin@nexts.com
- **Manager:** manager@nexts.com
- **User:** user@nexts.com

### 3. Test project-scoped permissions

- Manager chỉ có quyền trên project FSM_001
- User chỉ có quyền trên project CP_001

### 4. Test staff management

- 3 staff users với profiles đầy đủ
- Project assignments cho từng staff

## Lưu ý quan trọng

1. **Password:** Tất cả users đều sử dụng cùng một BCrypt hash password
2. **Tenant ID:** Tất cả dữ liệu thuộc tenant ID = 1 (NeXT Global)
3. **Foreign Keys:** Tất cả relationships đã được thiết lập đúng
4. **ON CONFLICT:** Sử dụng `ON CONFLICT DO NOTHING` để tránh lỗi duplicate
5. **Timestamps:** Tất cả records đều có timestamps tự động

## Troubleshooting

### Lỗi "Foreign key constraint"

- Đảm bảo V1 migration đã chạy thành công
- Kiểm tra thứ tự insert (tenant → plans → users → roles → permissions)

### Lỗi "Duplicate key"

- Sử dụng `ON CONFLICT DO NOTHING` để bỏ qua duplicates
- Có thể chạy migration nhiều lần an toàn

### Lỗi "Schema not found"

- Đảm bảo schemas `iam` và `auth` đã được tạo trong V1
- Kiểm tra cấu hình Flyway `create-schemas: true`

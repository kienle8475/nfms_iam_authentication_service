-- Version: V2
-- Description: Seed IAM plans, root user, default subscription, and sample data
-- Created: 2025-07-23

-- ========================
-- Seed plans
-- ========================
INSERT INTO iam.iam_plans (code, name, price_cents, max_users_per_project, max_admins, max_projects, is_trial, description)
VALUES 
  ('free',  'Free Plan',   0,     3, 1, 1, true,  'Gói miễn phí với giới hạn tối thiểu.'),
  ('basic', 'Basic Plan',  5000,  10, 2, 5, false, 'Gói cơ bản dành cho nhóm nhỏ.'),
  ('pro',   'Pro Plan',    15000, 50, 5, 20, false, 'Gói nâng cao cho tổ chức lớn.')
ON CONFLICT (code) DO NOTHING;

-- ========================
-- Seed default tenant
-- ========================
INSERT INTO iam.iam_tenants (id, name, code, display_name, plan, is_trial, status, created_at)
VALUES (1, 'NeXT Global', 'nexts_global', 'NeXT Global', 'FREE', true, 'active', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- ========================
-- Seed subscription for tenant 1
-- ========================
INSERT INTO iam.iam_subscriptions (tenant_id, plan_id, status, trial_expires_at, subscribed_at, expires_at)
SELECT 1, id, 'active', CURRENT_TIMESTAMP + interval '14 days', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + interval '30 days'
FROM iam.iam_plans
WHERE code = 'free'
ON CONFLICT DO NOTHING;

-- ========================
-- Seed permissions
-- ========================
INSERT INTO iam.iam_permissions (code, description, display_name)
VALUES 
  ('manage_users', 'Quản lý người dùng', 'Quản lý người dùng'),
  ('manage_roles', 'Quản lý vai trò', 'Quản lý vai trò'),
  ('view_audit_log', 'Xem nhật ký hệ thống', 'Xem nhật ký hệ thống'),
  ('manage_projects', 'Quản lý dự án', 'Quản lý dự án'),
  ('manage_staff', 'Quản lý nhân viên', 'Quản lý nhân viên'),
  ('view_reports', 'Xem báo cáo', 'Xem báo cáo'),
  ('manage_settings', 'Quản lý cài đặt', 'Quản lý cài đặt'),
  ('manage_api_keys', 'Quản lý API keys', 'Quản lý API keys')
ON CONFLICT (code) DO NOTHING;

-- ========================
-- Seed roles for tenant 1
-- ========================
INSERT INTO iam.iam_roles (tenant_id, name, description, is_global, created_at)
VALUES 
  (1, 'root', 'Root role for system admin', true, CURRENT_TIMESTAMP),
  (1, 'admin', 'Administrator role', true, CURRENT_TIMESTAMP),
  (1, 'manager', 'Project manager role', false, CURRENT_TIMESTAMP),
  (1, 'user', 'Regular user role', false, CURRENT_TIMESTAMP),
  (1, 'viewer', 'Read-only user role', false, CURRENT_TIMESTAMP)
ON CONFLICT (tenant_id, name) DO NOTHING;

-- ========================
-- Map permissions to roles
-- ========================
-- Root role gets all permissions
INSERT INTO iam.iam_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM iam.iam_roles r
CROSS JOIN iam.iam_permissions p
WHERE r.tenant_id = 1 AND r.name = 'root'
ON CONFLICT DO NOTHING;

-- Admin role gets most permissions
INSERT INTO iam.iam_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM iam.iam_roles r
JOIN iam.iam_permissions p ON p.code IN ('manage_users', 'manage_roles', 'manage_projects', 'manage_staff', 'view_reports', 'manage_settings', 'manage_api_keys')
WHERE r.tenant_id = 1 AND r.name = 'admin'
ON CONFLICT DO NOTHING;

-- Manager role gets project and staff management
INSERT INTO iam.iam_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM iam.iam_roles r
JOIN iam.iam_permissions p ON p.code IN ('manage_projects', 'manage_staff', 'view_reports')
WHERE r.tenant_id = 1 AND r.name = 'manager'
ON CONFLICT DO NOTHING;

-- User role gets basic permissions
INSERT INTO iam.iam_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM iam.iam_roles r
JOIN iam.iam_permissions p ON p.code IN ('view_reports')
WHERE r.tenant_id = 1 AND r.name = 'user'
ON CONFLICT DO NOTHING;

-- Viewer role gets read-only permissions
INSERT INTO iam.iam_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM iam.iam_roles r
JOIN iam.iam_permissions p ON p.code IN ('view_reports')
WHERE r.tenant_id = 1 AND r.name = 'viewer'
ON CONFLICT DO NOTHING;

-- ========================
-- Create sample users
-- ========================
INSERT INTO iam.iam_users (tenant_id, email, password_hash, full_name, phone, is_super_admin, is_active, status, created_at)
VALUES 
  (1, 'root@nexts.com', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'System Root', '+84123456789', true, true, 'active', CURRENT_TIMESTAMP),
  (1, 'admin@nexts.com', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'System Administrator', '+84123456790', false, true, 'active', CURRENT_TIMESTAMP),
  (1, 'manager@nexts.com', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'Project Manager', '+84123456791', false, true, 'active', CURRENT_TIMESTAMP),
  (1, 'user@nexts.com', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'Regular User', '+84123456792', false, true, 'active', CURRENT_TIMESTAMP)
ON CONFLICT (tenant_id, email) DO NOTHING;

-- ========================
-- Create sample projects
-- ========================
INSERT INTO iam.iam_projects (tenant_id, name, code, client_name, client_code, app_name, status, created_at)
VALUES 
  (1, 'Field Service Management', 'FSM_001', 'NeXT Global', 'NEXT001', 'FSM App', 'active', CURRENT_TIMESTAMP),
  (1, 'Customer Portal', 'CP_001', 'NeXT Global', 'NEXT001', 'Customer Portal', 'active', CURRENT_TIMESTAMP),
  (1, 'Admin Dashboard', 'AD_001', 'NeXT Global', 'NEXT001', 'Admin Dashboard', 'active', CURRENT_TIMESTAMP)
ON CONFLICT (tenant_id, code) DO NOTHING;

-- ========================
-- Assign roles to users
-- ========================
-- Root user gets root role (no project scope)
INSERT INTO iam.iam_user_roles (user_id, role_id, project_id)
SELECT u.id, r.id, NULL
FROM iam.iam_users u
JOIN iam.iam_roles r ON u.tenant_id = r.tenant_id AND r.name = 'root'
WHERE u.email = 'root@nexts.com'
ON CONFLICT DO NOTHING;

-- Admin user gets admin role (no project scope)
INSERT INTO iam.iam_user_roles (user_id, role_id, project_id)
SELECT u.id, r.id, NULL
FROM iam.iam_users u
JOIN iam.iam_roles r ON u.tenant_id = r.tenant_id AND r.name = 'admin'
WHERE u.email = 'admin@nexts.com'
ON CONFLICT DO NOTHING;

-- Manager user gets manager role for FSM project
INSERT INTO iam.iam_user_roles (user_id, role_id, project_id)
SELECT u.id, r.id, p.id
FROM iam.iam_users u
JOIN iam.iam_roles r ON u.tenant_id = r.tenant_id AND r.name = 'manager'
JOIN iam.iam_projects p ON u.tenant_id = p.tenant_id AND p.code = 'FSM_001'
WHERE u.email = 'manager@nexts.com'
ON CONFLICT DO NOTHING;

-- Regular user gets user role for Customer Portal project
INSERT INTO iam.iam_user_roles (user_id, role_id, project_id)
SELECT u.id, r.id, p.id
FROM iam.iam_users u
JOIN iam.iam_roles r ON u.tenant_id = r.tenant_id AND r.name = 'user'
JOIN iam.iam_projects p ON u.tenant_id = p.tenant_id AND p.code = 'CP_001'
WHERE u.email = 'user@nexts.com'
ON CONFLICT DO NOTHING;

-- ========================
-- Create sample staff users
-- ========================
INSERT INTO iam.staff_users (tenant_id, username, phone_number, password_hash, user_type, is_active, created_at)
VALUES 
  (1, 'staff001', '+84123456793', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'admin_created', true, CURRENT_TIMESTAMP),
  (1, 'staff002', '+84123456794', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'admin_created', true, CURRENT_TIMESTAMP),
  (1, 'staff003', '+84123456795', '$2a$10$y8V7TkM6G5QX2.3jfnr0D.n6MaC3YkF8JvU1AGrmNLjK1RZa3XJ1a', 'self_registered', true, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;
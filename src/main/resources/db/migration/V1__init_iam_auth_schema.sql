-- Version: V1
-- Description: Init IAM + Auth schema with tenant, subscription, and RBAC
-- Created: 2025-07-23

-- ===================
-- SCHEMA INIT
-- ===================
CREATE SCHEMA IF NOT EXISTS iam;
CREATE SCHEMA IF NOT EXISTS auth;

-- ===================
-- TENANT MANAGEMENT
-- ===================
CREATE TABLE iam.iam_tenants (
    id BIGSERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    code TEXT UNIQUE NOT NULL,
    display_name TEXT,
    logo_url TEXT,
    theme_color TEXT,
    domain TEXT UNIQUE,
    allowed_email_domains TEXT[],
    plan TEXT DEFAULT 'FREE',
    trial_expires_at TIMESTAMP,
    subscription_expires_at TIMESTAMP,
    is_trial BOOLEAN DEFAULT TRUE,
    timezone TEXT DEFAULT 'Asia/Ho_Chi_Minh',
    language TEXT DEFAULT 'vi',
    status TEXT DEFAULT 'active',
    version INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===================
-- PLAN & SUBSCRIPTION
-- ===================
CREATE TABLE iam.iam_plans (
    id BIGSERIAL PRIMARY KEY,
    code TEXT UNIQUE NOT NULL,
    name TEXT NOT NULL,
    price_cents INTEGER DEFAULT 0,
    max_users_per_project INTEGER,
    max_admins INTEGER,
    max_projects INTEGER,
    is_trial BOOLEAN DEFAULT FALSE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE iam.iam_subscriptions (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE,
    plan_id BIGINT REFERENCES iam.iam_plans(id),
    status TEXT DEFAULT 'active',
    trial_expires_at TIMESTAMP,
    subscribed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    current_usage JSONB,
    metadata JSONB
);

-- ===================
-- IAM CORE TABLES
-- ===================
CREATE TABLE iam.iam_projects (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    code TEXT NOT NULL,
    version INT DEFAULT 0,
    client_name TEXT,
    client_logo_url TEXT,
    client_code TEXT,
    client_id TEXT,
    client_secret TEXT,
    client_redirect_uri TEXT,
    app_url TEXT,
    app_name TEXT,
    app_logo_url TEXT,
    start_date DATE,
    end_date DATE,
    status TEXT DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    UNIQUE (tenant_id, code)
);

CREATE TABLE iam.iam_users (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE,
    email TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    full_name TEXT,
    phone TEXT,
    is_super_admin BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    must_change_password BOOLEAN DEFAULT FALSE,
    status TEXT DEFAULT 'active',
    version INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, email)
);

CREATE TABLE iam.iam_roles (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    description TEXT,
    is_global BOOLEAN DEFAULT FALSE,
    version INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, name)
);

CREATE TABLE iam.iam_permissions (
    id BIGSERIAL PRIMARY KEY,
    code TEXT UNIQUE NOT NULL,
    description TEXT,
    display_name TEXT,
    version INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE iam.iam_role_permissions (
    role_id BIGINT REFERENCES iam.iam_roles(id) ON DELETE CASCADE,
    permission_id BIGINT REFERENCES iam.iam_permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE iam.iam_user_roles (
    user_id BIGINT REFERENCES iam.iam_users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES iam.iam_roles(id) ON DELETE CASCADE,
    project_id BIGINT REFERENCES iam.iam_projects(id) ON DELETE CASCADE,
    CONSTRAINT uq_user_role_project UNIQUE (user_id, role_id, project_id)
);

CREATE TABLE iam.iam_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor_user_id BIGINT REFERENCES iam.iam_users(id),
    action TEXT NOT NULL,
    resource_type TEXT,
    resource_id BIGINT,
    payload JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE iam.iam_api_keys (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT REFERENCES iam.iam_tenants(id),
    name TEXT NOT NULL,
    hashed_key TEXT NOT NULL,
    scopes TEXT[],
    expires_at TIMESTAMP,
    version INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- ===================
-- AUTH MODULE TABLES
-- ===================
CREATE TABLE auth.auth_sessions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES iam.iam_users(id) ON DELETE CASCADE,
    refresh_token TEXT NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE auth.auth_login_attempts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES iam.iam_users(id),
    email TEXT,
    ip_address TEXT,
    user_agent TEXT,
    is_success BOOLEAN,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE auth.auth_user_mfa (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES iam.iam_users(id) ON DELETE CASCADE,
    type TEXT NOT NULL,
    secret TEXT,
    is_enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE auth.auth_user_devices (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES iam.iam_users(id) ON DELETE CASCADE,
    device_info TEXT,
    ip_address TEXT,
    last_active TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===================
-- STAFF USER MODULE TABLES
-- ===================

CREATE TABLE iam.staff_users (
    id BIGSERIAL PRIMARY KEY,
    username TEXT,
    phone_number TEXT,
    password_hash TEXT NOT NULL,
    user_type TEXT NOT NULL, -- 'admin_created' hoặc 'self_registered'
    external_id TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    last_login_at TIMESTAMP,
    login_fail_count INT DEFAULT 0,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Thêm bảng staff_profiles cho thông tin cá nhân nhân viên
CREATE TABLE iam.staff_profiles (
    id BIGSERIAL PRIMARY KEY,
    staff_user_id BIGINT REFERENCES iam.staff_users(id) ON DELETE CASCADE,
    full_name TEXT,
    email TEXT,
    date_of_birth DATE,
    gender TEXT,
    address TEXT,
    avatar_url TEXT,
    status TEXT,
    note TEXT,
    identity_number TEXT,
    identity_issued_date DATE,
    identity_issued_place TEXT,
    emergency_contact_name TEXT,
    emergency_contact_phone TEXT,
    bank_account_number TEXT,
    bank_name TEXT,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE TABLE iam.staff_project_assignments (
    id BIGSERIAL PRIMARY KEY,
    staff_user_id BIGINT REFERENCES iam.staff_users(id) ON DELETE CASCADE,
    project_id BIGINT NOT NULL,
    assigned_by BIGINT REFERENCES iam.iam_users(id),
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    start_date DATE,
    end_date DATE,
    status TEXT,
    role_in_project TEXT,
    note TEXT,
    metadata JSONB,
    deleted_at TIMESTAMP
);

-- ===================
-- MIGRATION UPDATE FOR MULTI-TENANT STAFF MODULE
-- ===================

-- Thêm tenant_id cho staff_users
ALTER TABLE iam.staff_users ADD COLUMN IF NOT EXISTS tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE;

-- Thêm tenant_id cho staff_profiles
ALTER TABLE iam.staff_profiles ADD COLUMN IF NOT EXISTS tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE;

-- Thêm tenant_id cho staff_project_assignments
ALTER TABLE iam.staff_project_assignments ADD COLUMN IF NOT EXISTS tenant_id BIGINT REFERENCES iam.iam_tenants(id) ON DELETE CASCADE;

-- Index tối ưu cho các trường tenant_id và project_id
CREATE INDEX IF NOT EXISTS idx_staff_users_tenant_id ON iam.staff_users(tenant_id);
CREATE INDEX IF NOT EXISTS idx_staff_profiles_tenant_id ON iam.staff_profiles(tenant_id);
CREATE INDEX IF NOT EXISTS idx_staff_project_assignments_tenant_id ON iam.staff_project_assignments(tenant_id);
CREATE INDEX IF NOT EXISTS idx_staff_project_assignments_project_id ON iam.staff_project_assignments(project_id);

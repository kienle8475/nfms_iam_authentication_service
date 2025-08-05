-- Create tenant_registrations table
CREATE TABLE iam.tenant_registrations (
    id BIGSERIAL PRIMARY KEY,
    registration_id VARCHAR(50) UNIQUE NOT NULL,
    
    -- Admin User Information
    admin_first_name VARCHAR(50) NOT NULL,
    admin_last_name VARCHAR(50) NOT NULL,
    admin_email VARCHAR(255) NOT NULL,
    admin_phone VARCHAR(20) NOT NULL,

    -- Business Information
    company_name VARCHAR(100) NOT NULL,
    company_address VARCHAR(200),
    company_city VARCHAR(50),
    company_state VARCHAR(50),
    company_postal_code VARCHAR(20),
    company_country VARCHAR(50),
    company_phone VARCHAR(20),
    company_website VARCHAR(100),
    
    -- Subscription Information
    subscription_plan VARCHAR(20) NOT NULL DEFAULT 'FREE',
    max_users INTEGER NOT NULL DEFAULT 10,
    max_storage_gb INTEGER NOT NULL DEFAULT 10,
    
    -- Verification Information
    verification_code VARCHAR(10) NOT NULL,
    verification_attempts INTEGER NOT NULL DEFAULT 0,
    max_verification_attempts INTEGER NOT NULL DEFAULT 5,
    
    -- Status Information
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP,
    approved_at TIMESTAMP,
    rejected_at TIMESTAMP,
    
    -- Admin Review Information
    admin_notes TEXT,
    rejection_reason TEXT,
    approved_by VARCHAR(100),
    rejected_by VARCHAR(100),
    
    -- Tenant and User IDs after approval
    tenant_id BIGINT,
    admin_user_id BIGINT,
    
    -- Constraints
    CONSTRAINT chk_subscription_plan CHECK (subscription_plan IN ('free', 'basic', 'pro')),
    CONSTRAINT chk_status CHECK (status IN ('PENDING_VERIFICATION', 'VERIFIED', 'APPROVED', 'REJECTED', 'EXPIRED')),
    CONSTRAINT chk_max_users CHECK (max_users > 0),
    CONSTRAINT chk_max_storage CHECK (max_storage_gb > 0),
    CONSTRAINT chk_verification_attempts CHECK (verification_attempts >= 0),
    CONSTRAINT chk_max_verification_attempts CHECK (max_verification_attempts > 0)
);

-- Create indexes for better performance
CREATE INDEX idx_tenant_registrations_registration_id ON iam.tenant_registrations(registration_id);
CREATE INDEX idx_tenant_registrations_admin_email ON iam.tenant_registrations(admin_email);
CREATE INDEX idx_tenant_registrations_status ON iam.tenant_registrations(status);
CREATE INDEX idx_tenant_registrations_created_at ON iam.tenant_registrations(created_at);
CREATE INDEX idx_tenant_registrations_expires_at ON iam.tenant_registrations(expires_at);
CREATE INDEX idx_tenant_registrations_verified_at ON iam.tenant_registrations(verified_at);

-- Create composite indexes for common queries
CREATE INDEX idx_tenant_registrations_status_created ON iam.tenant_registrations(status, created_at);
CREATE INDEX idx_tenant_registrations_status_expires ON iam.tenant_registrations(status, expires_at);

-- Add comments for documentation
COMMENT ON TABLE iam.tenant_registrations IS 'Stores tenant registration requests with email verification workflow';
COMMENT ON COLUMN iam.tenant_registrations.registration_id IS 'Unique registration identifier (format: REG-XXXXXXXX)';
COMMENT ON COLUMN iam.tenant_registrations.verification_code IS '6-digit verification code sent to admin email';
COMMENT ON COLUMN iam.tenant_registrations.status IS 'Current status of the registration process';
COMMENT ON COLUMN iam.tenant_registrations.expires_at IS 'When the registration expires (24 hours for verification, 7 days for admin review)';
COMMENT ON COLUMN iam.tenant_registrations.tenant_id IS 'Reference to created tenant after approval';
COMMENT ON COLUMN iam.tenant_registrations.admin_user_id IS 'Reference to created admin user after approval'; 
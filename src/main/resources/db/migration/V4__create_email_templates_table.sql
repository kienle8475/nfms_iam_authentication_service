-- Create email templates table for i18n support
CREATE TABLE iam.email_templates (
    id BIGSERIAL PRIMARY KEY,
    template_code VARCHAR(100) NOT NULL UNIQUE,
    template_name VARCHAR(255) NOT NULL,
    subject_template TEXT NOT NULL,
    body_template TEXT NOT NULL,
    locale VARCHAR(10) NOT NULL DEFAULT 'en',
    is_active BOOLEAN NOT NULL DEFAULT true,
    template_type VARCHAR(50) NOT NULL DEFAULT 'HTML', -- HTML, TEXT, MARKDOWN
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- Create index for efficient template lookup
CREATE INDEX idx_email_templates_code_locale ON iam.email_templates(template_code, locale);
CREATE INDEX idx_email_templates_active ON iam.email_templates(is_active);

-- Insert default email templates
INSERT INTO iam.email_templates (template_code, template_name, subject_template, body_template, locale, template_type, description) VALUES
-- Tenant Registration Verification (English)
('TENANT_REGISTRATION_VERIFICATION-EN', 'Tenant Registration Verification', 
 'Verify Your Tenant Registration - {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Verify Your Tenant Registration</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Hello {{firstName}},</h2>
        
        <p>Thank you for registering your tenant <strong>{{tenantName}}</strong>. Please use the following verification code to complete your registration:</p>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 20px; text-align: center; margin: 20px 0;">
            <h3 style="margin: 0; color: #007bff;">Verification Code</h3>
            <div style="font-size: 24px; font-weight: bold; color: #28a745; margin: 10px 0;">{{verificationCode}}</div>
            <p style="margin: 0; font-size: 14px; color: #6c757d;">Registration ID: {{registrationId}}</p>
        </div>
        
        <p><strong>Important:</strong> This code will expire in 24 hours.</p>
        
        <p>If you didn''t request this registration, please ignore this email.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Best regards,<br>
            IAM Authentication Service Team
        </p>
    </div>
</body>
</html>', 
 'en', 'HTML', 'Email template for tenant registration verification'),

-- Tenant Registration Verification (Vietnamese)
('TENANT_REGISTRATION_VERIFICATION-VN', 'Xác thực đăng ký tenant', 
 'Xác thực đăng ký tenant - {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Xác thực đăng ký tenant</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Xin chào {{firstName}},</h2>
        
        <p>Cảm ơn bạn đã đăng ký tenant <strong>{{tenantName}}</strong>. Vui lòng sử dụng mã xác thực sau để hoàn tất đăng ký:</p>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 20px; text-align: center; margin: 20px 0;">
            <h3 style="margin: 0; color: #007bff;">Mã xác thực</h3>
            <div style="font-size: 24px; font-weight: bold; color: #28a745; margin: 10px 0;">{{verificationCode}}</div>
            <p style="margin: 0; font-size: 14px; color: #6c757d;">ID đăng ký: {{registrationId}}</p>
        </div>
        
        <p><strong>Quan trọng:</strong> Mã này sẽ hết hạn sau 24 giờ.</p>
        
        <p>Nếu bạn không yêu cầu đăng ký này, vui lòng bỏ qua email này.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Trân trọng,<br>
            Đội ngũ IAM Authentication Service
        </p>
    </div>
</body>
</html>', 
 'vi', 'HTML', 'Email template for tenant registration verification in Vietnamese'),

-- Tenant Registration Approval (English)
('TENANT_REGISTRATION_APPROVAL-EN', 'Tenant Registration Approval', 
 'Your Tenant Registration Has Been Approved - {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tenant Registration Approved</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Hello {{firstName}},</h2>
        
        <div style="background-color: #d4edda; border: 1px solid #c3e6cb; border-radius: 5px; padding: 20px; margin: 20px 0;">
            <h3 style="margin: 0; color: #155724;">🎉 Congratulations!</h3>
            <p style="margin: 10px 0 0 0;">Your tenant registration for <strong>"{{tenantName}}"</strong> has been approved.</p>
        </div>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 15px; margin: 20px 0;">
            <p style="margin: 0;"><strong>Tenant Domain:</strong> {{tenantDomain}}</p>
        </div>
        
        <p>You can now access your tenant portal and start using the system.</p>
        
        <p>If you have any questions, please contact our support team.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Best regards,<br>
            IAM Authentication Service Team
        </p>
    </div>
</body>
</html>', 
 'en', 'HTML', 'Email template for tenant registration approval'),

-- Tenant Registration Approval (Vietnamese)
('TENANT_REGISTRATION_APPROVAL-VN', 'Phê duyệt đăng ký tenant', 
 'Đăng ký tenant của bạn đã được phê duyệt - {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng ký tenant được phê duyệt</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Xin chào {{firstName}},</h2>
        
        <div style="background-color: #d4edda; border: 1px solid #c3e6cb; border-radius: 5px; padding: 20px; margin: 20px 0;">
            <h3 style="margin: 0; color: #155724;">🎉 Chúc mừng!</h3>
            <p style="margin: 10px 0 0 0;">Đăng ký tenant <strong>"{{tenantName}}"</strong> của bạn đã được phê duyệt.</p>
        </div>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 15px; margin: 20px 0;">
            <p style="margin: 0;"><strong>Domain tenant:</strong> {{tenantDomain}}</p>
        </div>
        
        <p>Bạn có thể truy cập portal tenant và bắt đầu sử dụng hệ thống.</p>
        
        <p>Nếu có bất kỳ câu hỏi nào, vui lòng liên hệ đội ngũ hỗ trợ.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Trân trọng,<br>
            Đội ngũ IAM Authentication Service
        </p>
    </div>
</body>
</html>', 
 'vi', 'HTML', 'Email template for tenant registration approval in Vietnamese'),

-- Tenant Registration Rejection (English)
('TENANT_REGISTRATION_REJECTION-EN', 'Tenant Registration Rejection', 
 'Your Tenant Registration Has Been Rejected - {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tenant Registration Rejected</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Hello {{firstName}},</h2>
        
        <div style="background-color: #f8d7da; border: 1px solid #f5c6cb; border-radius: 5px; padding: 20px; margin: 20px 0;">
            <h3 style="margin: 0; color: #721c24;">⚠️ Registration Rejected</h3>
            <p style="margin: 10px 0 0 0;">We regret to inform you that your tenant registration for <strong>"{{tenantName}}"</strong> has been rejected.</p>
        </div>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 15px; margin: 20px 0;">
            <p style="margin: 0;"><strong>Reason:</strong> {{rejectionReason}}</p>
        </div>
        
        <p>If you believe this is an error or would like to provide additional information, please contact our support team.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Best regards,<br>
            IAM Authentication Service Team
        </p>
    </div>
</body>
</html>', 
 'en', 'HTML', 'Email template for tenant registration rejection'),

-- Tenant Registration Rejection (Vietnamese)
('TENANT_REGISTRATION_REJECTION-VN', 'Từ chối đăng ký tenant', 
 'Đăng ký tenant của bạn đã bị từ chối - {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Đăng ký tenant bị từ chối</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Xin chào {{firstName}},</h2>
        
        <div style="background-color: #f8d7da; border: 1px solid #f5c6cb; border-radius: 5px; padding: 20px; margin: 20px 0;">
            <h3 style="margin: 0; color: #721c24;">⚠️ Đăng ký bị từ chối</h3>
            <p style="margin: 10px 0 0 0;">Chúng tôi rất tiếc phải thông báo rằng đăng ký tenant <strong>"{{tenantName}}"</strong> của bạn đã bị từ chối.</p>
        </div>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 15px; margin: 20px 0;">
            <p style="margin: 0;"><strong>Lý do:</strong> {{rejectionReason}}</p>
        </div>
        
        <p>Nếu bạn cho rằng đây là lỗi hoặc muốn cung cấp thêm thông tin, vui lòng liên hệ đội ngũ hỗ trợ.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Trân trọng,<br>
            Đội ngũ IAM Authentication Service
        </p>
    </div>
</body>
</html>', 
 'vi', 'HTML', 'Email template for tenant registration rejection in Vietnamese'),

-- Password Reset (English)
('PASSWORD_RESET-EN', 'Password Reset Request', 
 'Password Reset Request', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Password Reset Request</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Hello {{firstName}},</h2>
        
        <p>You have requested to reset your password. Please use the following token:</p>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 20px; text-align: center; margin: 20px 0;">
            <h3 style="margin: 0; color: #007bff;">Reset Token</h3>
            <div style="font-size: 24px; font-weight: bold; color: #28a745; margin: 10px 0;">{{resetToken}}</div>
        </div>
        
        <p><strong>Important:</strong> This token will expire in 1 hour.</p>
        
        <p>If you didn''t request this password reset, please ignore this email.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Best regards,<br>
            IAM Authentication Service Team
        </p>
    </div>
</body>
</html>', 
 'en', 'HTML', 'Email template for password reset'),

-- Password Reset (Vietnamese)
('PASSWORD_RESET-VN', 'Yêu cầu đặt lại mật khẩu', 
 'Yêu cầu đặt lại mật khẩu', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Yêu cầu đặt lại mật khẩu</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Xin chào {{firstName}},</h2>
        
        <p>Bạn đã yêu cầu đặt lại mật khẩu. Vui lòng sử dụng token sau:</p>
        
        <div style="background-color: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; padding: 20px; text-align: center; margin: 20px 0;">
            <h3 style="margin: 0; color: #007bff;">Token đặt lại</h3>
            <div style="font-size: 24px; font-weight: bold; color: #28a745; margin: 10px 0;">{{resetToken}}</div>
        </div>
        
        <p><strong>Quan trọng:</strong> Token này sẽ hết hạn sau 1 giờ.</p>
        
        <p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Trân trọng,<br>
            Đội ngũ IAM Authentication Service
        </p>
    </div>
</body>
</html>', 
 'vi', 'HTML', 'Email template for password reset in Vietnamese'),

-- Welcome Email (English)
('WELCOME_EMAIL-EN', 'Welcome Email', 
 'Welcome to {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Welcome to {{tenantName}}</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Hello {{firstName}},</h2>
        
        <div style="background-color: #d1ecf1; border: 1px solid #bee5eb; border-radius: 5px; padding: 20px; margin: 20px 0;">
            <h3 style="margin: 0; color: #0c5460;">🎉 Welcome to {{tenantName}}!</h3>
            <p style="margin: 10px 0 0 0;">Your account has been successfully created.</p>
        </div>
        
        <p>You can now log in to your account and start using the system.</p>
        
        <p>If you have any questions, please contact our support team.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Best regards,<br>
            IAM Authentication Service Team
        </p>
    </div>
</body>
</html>', 
 'en', 'HTML', 'Email template for welcome email'),

-- Welcome Email (Vietnamese)
('WELCOME_EMAIL-VN', 'Email chào mừng', 
 'Chào mừng đến với {{tenantName}}', 
 '<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Chào mừng đến với {{tenantName}}</title>
</head>
<body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
        <h2 style="color: #2c3e50;">Xin chào {{firstName}},</h2>
        
        <div style="background-color: #d1ecf1; border: 1px solid #bee5eb; border-radius: 5px; padding: 20px; margin: 20px 0;">
            <h3 style="margin: 0; color: #0c5460;">🎉 Chào mừng đến với {{tenantName}}!</h3>
            <p style="margin: 10px 0 0 0;">Tài khoản của bạn đã được tạo thành công.</p>
        </div>
        
        <p>Bạn có thể đăng nhập vào tài khoản và bắt đầu sử dụng hệ thống.</p>
        
        <p>Nếu có bất kỳ câu hỏi nào, vui lòng liên hệ đội ngũ hỗ trợ.</p>
        
        <hr style="border: none; border-top: 1px solid #dee2e6; margin: 30px 0;">
        
        <p style="font-size: 14px; color: #6c757d;">
            Trân trọng,<br>
            Đội ngũ IAM Authentication Service
        </p>
    </div>
</body>
</html>', 
 'vi', 'HTML', 'Email template for welcome email in Vietnamese');

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_email_templates_updated_at 
    BEFORE UPDATE ON iam.email_templates 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column(); 
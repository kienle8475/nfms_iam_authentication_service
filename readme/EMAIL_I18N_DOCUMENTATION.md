# Email Internationalization (i18n) System Documentation

## Overview

The Email Internationalization (i18n) system provides a comprehensive solution for managing email templates with multi-language support. The system stores templates in the database, supports multiple locales, and uses Thymeleaf for template processing.

## Features

- **Database-stored templates**: All email templates are stored in the database for easy management
- **Multi-language support**: Support for multiple locales (English, Vietnamese, etc.)
- **Locale fallback**: Automatic fallback to English if a specific locale is not available
- **Template types**: Support for HTML, TEXT, and MARKDOWN template types
- **Thymeleaf integration**: Powerful template processing with variable substitution
- **Admin management**: Complete CRUD operations for template management
- **Preview and testing**: Built-in preview and testing capabilities

## Database Schema

### Email Templates Table

```sql
CREATE TABLE iam.email_templates (
    id BIGSERIAL PRIMARY KEY,
    template_code VARCHAR(100) NOT NULL UNIQUE,
    template_name VARCHAR(255) NOT NULL,
    subject_template TEXT NOT NULL,
    body_template TEXT NOT NULL,
    locale VARCHAR(10) NOT NULL DEFAULT 'en',
    is_active BOOLEAN NOT NULL DEFAULT true,
    template_type VARCHAR(50) NOT NULL DEFAULT 'HTML',
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);
```

## Template Types

### 1. TENANT_REGISTRATION_VERIFICATION

- **Purpose**: Email sent when a tenant registers
- **Variables**: `firstName`, `registrationId`, `verificationCode`, `tenantName`
- **Locales**: English (en), Vietnamese (vi)

### 2. TENANT_REGISTRATION_APPROVAL

- **Purpose**: Email sent when tenant registration is approved
- **Variables**: `firstName`, `tenantName`, `tenantDomain`
- **Locales**: English (en), Vietnamese (vi)

### 3. TENANT_REGISTRATION_REJECTION

- **Purpose**: Email sent when tenant registration is rejected
- **Variables**: `firstName`, `tenantName`, `rejectionReason`
- **Locales**: English (en), Vietnamese (vi)

### 4. PASSWORD_RESET

- **Purpose**: Email sent for password reset requests
- **Variables**: `firstName`, `resetToken`
- **Locales**: English (en), Vietnamese (vi)

### 5. WELCOME_EMAIL

- **Purpose**: Welcome email for new users
- **Variables**: `firstName`, `tenantName`
- **Locales**: English (en), Vietnamese (vi)

## API Endpoints

### Template Management

#### Get All Templates

```http
GET /api/v1/email-templates
Authorization: Bearer <token>
```

#### Get Template by ID

```http
GET /api/v1/email-templates/{id}
Authorization: Bearer <token>
```

#### Get Templates by Locale

```http
GET /api/v1/email-templates/locale/{locale}
Authorization: Bearer <token>
```

#### Get Templates by Type

```http
GET /api/v1/email-templates/type/{templateType}
Authorization: Bearer <token>
```

#### Search Templates

```http
GET /api/v1/email-templates/search/code?pattern={pattern}
GET /api/v1/email-templates/search/name?pattern={pattern}
Authorization: Bearer <token>
```

#### Create Template

```http
POST /api/v1/email-templates
Authorization: Bearer <token>
Content-Type: application/json

{
    "templateCode": "CUSTOM_TEMPLATE",
    "templateName": "Custom Email Template",
    "subjectTemplate": "Subject: {{title}}",
    "bodyTemplate": "<h1>Hello {{name}}</h1>",
    "locale": "en",
    "isActive": true,
    "templateType": "HTML",
    "description": "Custom template description"
}
```

#### Update Template

```http
PUT /api/v1/email-templates/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
    "templateName": "Updated Template Name",
    "subjectTemplate": "Updated Subject: {{title}}",
    "bodyTemplate": "<h1>Updated Hello {{name}}</h1>",
    "isActive": true,
    "templateType": "HTML",
    "description": "Updated description"
}
```

#### Delete Template

```http
DELETE /api/v1/email-templates/{id}
Authorization: Bearer <token>
```

#### Toggle Template Status

```http
PATCH /api/v1/email-templates/{id}/toggle-status
Authorization: Bearer <token>
```

#### Get Template Statistics

```http
GET /api/v1/email-templates/statistics
Authorization: Bearer <token>
```

### Template Testing and Preview

#### Test Email Template

```http
POST /api/v1/email-templates/test?email=test@example.com&templateCode=TENANT_REGISTRATION_VERIFICATION&locale=en
Authorization: Bearer <token>
```

#### Preview Email Template

```http
POST /api/v1/email-templates/preview?templateCode=TENANT_REGISTRATION_VERIFICATION&locale=en
Authorization: Bearer <token>
Content-Type: application/json

{
    "firstName": "John",
    "tenantName": "Test Company",
    "verificationCode": "123456",
    "registrationId": "REG-001"
}
```

## Usage Examples

### Sending an Email with i18n Support

```java
// Inject the EmailService
@Autowired
private EmailService emailService;

// Send tenant registration verification email
emailService.sendTenantRegistrationVerificationEmail(
    "user@example.com",
    "John",
    "REG-001",
    "123456",
    "Test Company",
    "en" // or "vi" for Vietnamese
);
```

### Using the Generic Template Method

```java
// Send email using any template
Map<String, Object> templateData = new HashMap<>();
templateData.put("firstName", "John");
templateData.put("tenantName", "Test Company");
templateData.put("verificationCode", "123456");

emailService.sendEmailWithTemplate(
    "TENANT_REGISTRATION_VERIFICATION",
    "user@example.com",
    templateData,
    "en"
);
```

### Getting Localized Messages

```java
// Get localized message
String message = emailService.getLocalizedMessage("email.subject.verification", "en");
String messageWithArgs = emailService.getLocalizedMessage("welcome.message", new Object[]{"Test Company"}, "en");
```

## Template Variables

### Common Variables

All templates have access to these common variables:

- `currentYear`: Current year
- `currentDate`: Current date

### Template-Specific Variables

#### TENANT_REGISTRATION_VERIFICATION

- `firstName`: User's first name
- `registrationId`: Registration ID
- `verificationCode`: Verification code
- `tenantName`: Tenant name

#### TENANT_REGISTRATION_APPROVAL

- `firstName`: User's first name
- `tenantName`: Tenant name
- `tenantDomain`: Tenant domain

#### TENANT_REGISTRATION_REJECTION

- `firstName`: User's first name
- `tenantName`: Tenant name
- `rejectionReason`: Reason for rejection

#### PASSWORD_RESET

- `firstName`: User's first name
- `resetToken`: Password reset token

#### WELCOME_EMAIL

- `firstName`: User's first name
- `tenantName`: Tenant name

## Thymeleaf Template Syntax

### Basic Variable Substitution

```html
<h1>Hello {{firstName}}</h1>
<p>Welcome to {{tenantName}}</p>
```

### Conditional Statements

```html
<div th:if="${tenantName != null}">
  <p>Tenant: {{tenantName}}</p>
</div>
```

### Loops

```html
<ul>
  <li th:each="item : ${items}">{{item.name}}</li>
</ul>
```

### Date Formatting

```html
<p>Current Year: {{currentYear}}</p>
<p>Current Date: {{#dates.format(currentDate, 'yyyy-MM-dd')}}</p>
```

## Configuration

### Application Properties

```yaml
# Email Configuration
spring:
  mail:
    host: localhost
    port: 1025
    username: no-reply@example.com
    password:
    properties:
      mail:
        smtp:
          auth: false
          starttls:
            enable: false
    test-connection: false

  # Thymeleaf Configuration
  thymeleaf:
    cache: false
    mode: HTML
    encoding: UTF-8
    servlet:
      content-type: text/html

  # Internationalization Configuration
  messages:
    basename: messages
    encoding: UTF-8
    fallback-to-system-locale: false
    use-code-as-default-message: true

# Application Configuration
app:
  email:
    default-locale: en
```

### Message Properties Files

#### messages.properties (English)

```properties
common.welcome=Welcome
common.hello=Hello
email.subject.verification=Verify Your Tenant Registration
```

#### messages_vi.properties (Vietnamese)

```properties
common.welcome=Chào mừng
common.hello=Xin chào
email.subject.verification=Xác thực đăng ký tenant
```

## Security

### Role-Based Access Control

All template management endpoints require the `SYSTEM_ADMIN` role:

```java
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
```

### Template Validation

- Template codes must be unique
- Required fields validation
- HTML content sanitization (recommended for production)

## Best Practices

### 1. Template Design

- Use semantic HTML structure
- Include proper CSS styling for email clients
- Test templates across different email clients
- Use responsive design for mobile compatibility

### 2. Localization

- Always provide English fallback
- Use consistent terminology across languages
- Consider cultural differences in content
- Test with native speakers

### 3. Performance

- Cache frequently used templates
- Use database indexes for template lookup
- Monitor template processing performance

### 4. Security

- Sanitize user input in templates
- Validate template content
- Use HTTPS for email links
- Implement rate limiting for email sending

### 5. Monitoring

- Log email sending activities
- Monitor template usage statistics
- Track email delivery rates
- Set up alerts for template errors

## Troubleshooting

### Common Issues

#### Template Not Found

- Check if template exists in database
- Verify template code spelling
- Ensure template is active
- Check locale fallback logic

#### Template Processing Errors

- Validate Thymeleaf syntax
- Check variable names
- Ensure all required variables are provided
- Review template content for special characters

#### Email Sending Failures

- Verify SMTP configuration
- Check network connectivity
- Review email server logs
- Validate recipient email addresses

### Debug Mode

Enable debug logging for template processing:

```yaml
logging:
  level:
    com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.EmailService: DEBUG
    com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.EmailTemplateService: DEBUG
```

## Migration Guide

### From Static Templates

1. Create database migration for email_templates table
2. Migrate existing templates to database
3. Update EmailService to use new template system
4. Test all email functionality
5. Remove old static template files

### Adding New Locales

1. Create new message properties file (e.g., `messages_fr.properties`)
2. Add templates for new locale in database
3. Update locale configuration
4. Test with new locale

### Adding New Template Types

1. Update EmailTemplate.TemplateType enum
2. Add template processing logic
3. Update template validation
4. Test new template type

## Future Enhancements

### Planned Features

- Template versioning
- A/B testing for templates
- Template analytics
- Visual template editor
- Template import/export
- Advanced template variables
- Template scheduling
- Multi-tenant template isolation

### Integration Possibilities

- Email marketing platforms
- Customer communication platforms
- Notification services
- Analytics platforms
- Content management systems

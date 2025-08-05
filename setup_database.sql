-- Script để setup database cho IAM Authentication Service
-- Chạy với quyền superuser (postgres)

-- 1. Tạo database nếu chưa tồn tại
CREATE DATABASE iam_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.UTF-8'
    LC_CTYPE = 'en_US.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- 2. Kết nối vào database iam_db
\c iam_db;

-- 3. Tạo schemas
CREATE SCHEMA IF NOT EXISTS iam;
CREATE SCHEMA IF NOT EXISTS auth;

-- 4. Cấp quyền cho user postgres
GRANT ALL PRIVILEGES ON SCHEMA iam TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA auth TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA iam TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA auth TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA iam TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA auth TO postgres;

-- 5. Kiểm tra kết quả
SELECT 'Database setup completed successfully' as status; 
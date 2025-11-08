-- META-INF/sql/data.sql
INSERT INTO users (email, password, first_name, last_name, is_active, created_at, roles) 
VALUES ('admin@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdCvWfBXN7bJ5W2', 'Admin', 'User', true, CURRENT_TIMESTAMP, 'ADMIN,USER');

-- Password for admin user is: Admin123!
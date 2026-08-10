-- 插入默认管理员用户
-- @author czh
-- @since 2026-08-10
-- 默认密码: 123456 (BCrypt加密)

INSERT INTO users (username, password, email, nickname, enabled, created_at, updated_at)
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5H.D.BS.QyXJd1xX5G5Z6W', 'admin@mcp-platform.com', 'Administrator', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

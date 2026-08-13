-- 工具调用日志表
-- @author czh
-- @since 2026-08-13

CREATE TABLE IF NOT EXISTS tool_call_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    endpoint_id INTEGER,
    endpoint_name VARCHAR(200),
    endpoint_path VARCHAR(200),
    tool_id INTEGER,
    tool_name VARCHAR(100) NOT NULL,
    input_arguments TEXT,
    result_code VARCHAR(20),
    result_message TEXT,
    result_data TEXT,
    success BOOLEAN NOT NULL,
    duration_ms INTEGER,
    error_message TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tool_call_logs_endpoint ON tool_call_logs(endpoint_id);
CREATE INDEX IF NOT EXISTS idx_tool_call_logs_tool_name ON tool_call_logs(tool_name);
CREATE INDEX IF NOT EXISTS idx_tool_call_logs_success ON tool_call_logs(success);
CREATE INDEX IF NOT EXISTS idx_tool_call_logs_created_at ON tool_call_logs(created_at);

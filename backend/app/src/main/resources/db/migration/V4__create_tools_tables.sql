-- 创建工具配置表（版本控制模型）
-- @author czh
-- @since 2026-08-11

-- 工具表：每个 endpoint 下可配置多个工具
CREATE TABLE IF NOT EXISTS tools (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    endpoint_id INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(1000),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    published_version_id INTEGER,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (endpoint_id) REFERENCES endpoints(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_tools_endpoint ON tools(endpoint_id);
CREATE INDEX IF NOT EXISTS idx_tools_status ON tools(status);

-- 工具版本表：每个工具可以有多个脚本版本
CREATE TABLE IF NOT EXISTS tool_versions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tool_id INTEGER NOT NULL,
    version_number INTEGER NOT NULL,
    script_content TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tool_id) REFERENCES tools(id) ON DELETE CASCADE,
    UNIQUE(tool_id, version_number)
);

CREATE INDEX IF NOT EXISTS idx_tool_versions_tool ON tool_versions(tool_id);

-- 工具参数表：参数与版本关联（因为不同版本可能有不同参数）
CREATE TABLE IF NOT EXISTS tool_params (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    version_id INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    data_type VARCHAR(20) NOT NULL DEFAULT 'string',
    required BOOLEAN NOT NULL DEFAULT 0,
    sort_order INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (version_id) REFERENCES tool_versions(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_tool_params_version ON tool_params(version_id);

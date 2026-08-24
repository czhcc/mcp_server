# MCP工具管理平台

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-green.svg)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0.0-blue.svg)](https://spring.io/projects/spring-ai)
[![Vue](https://img.shields.io/badge/Vue-3.4-blue.svg)](https://vuejs.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

一个现代化的MCP（Model Context Protocol）工具管理平台，用于管理和配置MCP工具。

## 技术栈

### 后端

- **框架**: Spring Boot 4.1.0 + Spring AI 2.0.0
- **MCP**: spring-ai-starter-mcp-server-webmvc（Streamable HTTP传输）
- **数据库**: SQLite
- **数据访问**: Spring Data JPA
- **安全**: Spring Security + JWT
- **构建工具**: Maven
- **JDK**: 21

### 前端

- **框架**: Vue 3.4 + TypeScript
- **构建工具**: Vite
- **状态管理**: Pinia
- **路由**: Vue Router
- **样式**: Tailwind CSS
- **国际化**: Vue I18n
- **包管理**: pnpm

### 测试

- **后端**: JUnit 5 (JUnit Jupiter)
- **前端**: Vitest + jsdom

### 部署

- **容器化**: Docker + Docker Compose
- **Web服务器**: Nginx

## 项目结构

```
mcp_server/
├── backend/              # 后端服务
│   ├── bootstrap/        # 启动模块
│   ├── app/             # 业务模块
│   │   ├── src/main/java/com/trs/
│   │   │   ├── config/      # 配置类
│   │   │   ├── controller/  # 控制器
│   │   │   ├── entity/      # 实体类
│   │   │   ├── mcp/         # MCP动态注册中心与客户端测试器
│   │   │   ├── repository/  # 数据访问层
│   │   │   ├── security/    # 安全配置
│   │   │   └── service/     # 业务逻辑层
│   │   └── src/main/resources/
│   │       └── db/migration/  # 数据库迁移脚本
│   ├── common/          # 通用模块
│   │   └── src/main/java/com/trs/
│   │       ├── constant/    # 常量
│   │       ├── exception/   # 异常类
│   │       └── util/        # 工具类
│   └── pom.xml          # 父POM
├── frontend/            # 前端应用
│   ├── src/
│   │   ├── components/      # 组件
│   │   ├── pages/           # 页面（endpoints/, tools/, logs/, apikeys/）
│   │   ├── stores/          # Pinia状态管理
│   │   ├── locales/         # 国际化
│   │   ├── utils/           # 工具函数
│   │   └── types/           # TypeScript类型
│   ├── tests/unit/      # 单元测试
│   └── package.json
├── docs/                # 文档
│   └── coding-standards.md  # 代码规范
├── docker/              # Docker配置
│   ├── Dockerfile.backend
│   ├── Dockerfile.frontend
│   ├── docker-compose.yml
│   └── nginx.conf
└── README.md
```

## 快速开始

### 环境要求

- JDK 21
- Maven 3.9+
- Node.js 20+
- pnpm 8+
- Docker (可选)

### 配置环境

#### JDK和Maven配置

```bash
# Windows
set JAVA_HOME=D:\j2ee\jdk-21
set MAVEN_HOME=D:\opentools\apache\maven\apache-maven-3.9.16

# Maven配置
# 在settings.xml中配置私服地址：http://192.168.0.6:8081/nexus/content/groups/kypublic/
```

### 后端启动

```bash
cd backend

# 编译
mvn clean compile

# 运行测试
mvn test

# 打包（跳过测试编译，测试注解需适配Spring Boot 4）
mvn clean package -Dmaven.test.skip=true -pl bootstrap -am

# 启动应用
java -jar bootstrap/target/mcp-platform-bootstrap-1.0.0-SNAPSHOT.jar
```

后端服务将运行在 http://localhost:8080

### 前端启动

```bash
cd frontend

# 安装依赖
pnpm install

# 运行测试
pnpm test

# 开发模式启动
pnpm dev

# 生产构建
pnpm build
```

前端应用将运行在 http://localhost:3000

### 使用Docker部署

```bash
cd docker

# 复制环境变量文件
cp .env.example .env

# 按需修改 .env 中的后端、前端和开发服务器端口
# MCP_BACKEND_PORT=8080
# MCP_FRONTEND_PORT=80
# MCP_FRONTEND_DEV_PORT=3000

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

## 默认账号

- **用户名**: admin
- **密码**: 123456

## API文档

REST API 基础路径为 `http://localhost:8080/api`，主要接口：

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 用户登录 |
| GET | `/api/endpoints` | 获取端点列表 |
| POST | `/api/endpoints` | 创建端点 |
| POST | `/api/endpoints/{id}/publish` | 发布端点 |
| POST | `/api/endpoints/{id}/stop` | 停止端点 |
| POST | `/api/endpoints/{id}/test` | 测试端点（获取工具集） |
| GET | `/api/endpoints/{endpointId}/tools` | 获取端点下的工具列表 |
| POST | `/api/endpoints/{endpointId}/tools` | 创建工具 |
| PUT | `/api/tools/{id}` | 更新工具（创建新版本） |
| DELETE | `/api/tools/{id}` | 删除工具（含所有版本） |
| DELETE | `/api/tools/{toolId}/versions/{versionId}` | 删除指定版本（发布版本不可删除） |
| POST | `/api/tools/{id}/publish` | 发布工具版本 |
| POST | `/api/tools/{id}/unpublish` | 撤销工具发布 |
| POST | `/api/tools/{id}/test` | 测试工具脚本 |
| GET | `/api/tool-call-logs` | 查询工具调用日志（支持过滤分页） |
| GET | `/api/api-keys` | 获取API Key列表 |
| POST | `/api/api-keys` | 创建API Key |
| PUT | `/api/api-keys/{id}` | 更新API Key |
| PUT | `/api/api-keys/{id}/endpoints` | 更新API Key关联的Endpoint |
| DELETE | `/api/api-keys/{id}` | 删除API Key |

MCP端点基础路径为 `http://localhost:8080/mcp`，按配置路径自动拼接。

## MCP客户端使用API Key

MCP服务端点通过 API Key 进行访问控制，客户端需要在请求头中携带有效的 API Key 才能调用工具。

### 创建API Key

1. 登录管理后台（http://localhost:3000）
2. 进入"API Key管理"页面
3. 点击"新建API Key"
4. 填写名称、描述、过期时间（可选）
5. 选择该 Key 可访问的 Endpoint（支持多选）
6. 保存后复制生成的 API Key（格式：`mcp-xxxxxx`）

### 客户端配置

MCP客户端需要在请求头中添加 `X-API-Key`：

```http
X-API-Key: mcp-xxxxxx
```

### 使用示例

#### curl

```bash
# 初始化MCP会话
curl -X POST http://localhost:8080/mcp/search \
  -H "Content-Type: application/json" \
  -H "Accept: application/json, text/event-stream" \
  -H "X-API-Key: mcp-xxxxxx" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "initialize",
    "params": {
      "protocolVersion": "2025-03-26",
      "capabilities": {},
      "clientInfo": {
        "name": "my-client",
        "version": "1.0.0"
      }
    }
  }'
```

#### Python (使用 httpx)

```python
import httpx

headers = {
    "Content-Type": "application/json",
    "Accept": "application/json, text/event-stream",
    "X-API-Key": "mcp-xxxxxx"
}

payload = {
    "jsonrpc": "2.0",
    "id": 1,
    "method": "initialize",
    "params": {
        "protocolVersion": "2025-03-26",
        "capabilities": {},
        "clientInfo": {
            "name": "my-client",
            "version": "1.0.0"
        }
    }
}

response = httpx.post(
    "http://localhost:8080/mcp/search",
    headers=headers,
    json=payload
)
print(response.text)
```

### 权限说明

- 一个 API Key 可以关联多个 Endpoint
- 未关联任何 Endpoint 的 Key 无法访问任何端点
- Key 过期或被禁用后，所有关联的 Endpoint 都无法访问
- 请求未授权的 Endpoint 会返回 401 错误

## 统一认证透传

当对话系统（MCP客户端）和MCP工具中通过REST调用的业务系统使用统一认证时，MCP平台支持将认证令牌从客户端透传到业务系统，实现完整的认证链路。

### 工作原理

```
对话系统(MCP客户端)          MCP平台                     业务系统
       │                       │                           │
       │ tools/call            │                           │
       │ _meta.auth_token ────>│                           │
       │                       │ 提取 auth_token            │
       │                       │ 注入到 _mate 变量           │
       │                       │                           │
       │                       │ 脚本执行 rest() 调用        │
       │                       │ Authorization: Bearer xxx │
       │                       │ ──────────────────────────>│
       │                       │                           │ 验证令牌
       │                       │ <─── 返回业务结果 ─────────│
       │ <── 返回工具结果 ──────│                           │
```

整个过程由MCP平台自动处理，脚本开发者无需手动管理认证头。

### 客户端使用方式

MCP客户端在 `tools/call` 请求的 `_meta` 字段中携带认证令牌：

```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "rygx_search",
    "arguments": { "zjhm": "123456", "gxlx": "xygx" },
    "_meta": {
      "auth_token": "your-jwt-token-here"
    }
  }
}
```

MCP平台会自动将 `auth_token` 的值作为 `Authorization: Bearer <token>` 头注入到脚本中所有 `rest()` 调用。

### curl 示例

```bash
curl -X POST http://localhost:8080/mcp/search \
  -H "Content-Type: application/json" \
  -H "Accept: application/json, text/event-stream" \
  -H "X-API-Key: mcp-xxxxxx" \
  -H "Mcp-Session-Id: <session-id>" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
      "name": "rygx_search",
      "arguments": { "zjhm": "123456", "gxlx": "xygx" },
      "_meta": {
        "auth_token": "your-jwt-token-here"
      }
    }
  }'
```

### Python 示例

```python
import httpx

headers = {
    "Content-Type": "application/json",
    "Accept": "application/json, text/event-stream",
    "X-API-Key": "mcp-xxxxxx",
    "Mcp-Session-Id": "<session-id>"
}

payload = {
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
        "name": "rygx_search",
        "arguments": { "zjhm": "123456", "gxlx": "xygx" },
        "_meta": {
            "auth_token": "your-jwt-token-here"
        }
    }
}

response = httpx.post(
    "http://localhost:8080/mcp/search",
    headers=headers,
    json=payload
)
```

### Groovy脚本中的使用

脚本开发者可以通过 `_mate` 变量访问完整的 `_meta` 内容，也可以直接调用 `rest()` 方法（认证令牌会自动注入）：

```groovy
// 访问完整的 _meta 内容
println _mate

// 访问 auth_token
def token = _mate["auth_token"]

// rest() 调用会自动携带 Authorization: Bearer <auth_token> 头
def result = rest("GET", "http://business-system/api/data")

// 也支持 POST、自定义请求体
def result = rest("POST", "http://business-system/api/search", [keyword: "test"])
```

### 认证令牌注入规则

| 场景 | 行为 |
|------|------|
| `_meta` 中包含 `auth_token` | 自动注入 `Authorization: Bearer <token>` 到所有 `rest()` 调用 |
| `_meta` 中包含其他自定义字段 | 通过 `_mate` 变量供脚本访问，不注入到 REST 头 |
| `_meta` 中不包含 `auth_token` | `rest()` 调用不携带 `Authorization` 头 |
| 脚本中 `rest()` 显式传入 `Authorization` 头 | 显式传入的值会覆盖自动注入的值 |

### 日志记录

调用日志会完整记录 `_meta` 的内容（`auth_token` 值会被保留），可在"日志查看"页面的详情弹窗中查看 `_meta 元数据` 区块。

## 功能特性

- [x] 用户登录（JWT认证）
- [x] 多语言支持（中/英文）
- [x] 响应式界面设计（App Shell：侧边栏 + 业务内容区）
- [x] 完整的错误处理
- [x] MCP端点动态配置（增删改查）
- [x] MCP端点发布/停止（动态注册到Spring AI MCP Server）
- [x] MCP端点测试（以客户端身份连接并获取工具集）
- [x] MCP工具配置（多版本管理、脚本编辑、参数定义）
- [x] 工具版本查看与指定版本删除（发布版本受保护）
- [x] 工具调用日志（记录参数、结果、耗时，支持多条件过滤查询）
- [x] API Key访问控制（一Key对多Endpoint，启用/禁用、过期时间管理）
- [x] 统一认证透传（通过 MCP `_meta` 传递认证令牌，自动注入到REST调用）
- [x] Groovy脚本支持 `rest()` 调用外部REST API（自动携带认证令牌）

## 开发规范

详见 [docs/coding-standards.md](docs/coding-standards.md)

### 关键规范

1. **禁止在main分支上直接提交代码**
2. 使用分支进行开发：`feature/{功能名}`
3. 代码审查通过后合并
4. 测试先行（TDD）
5. 使用Lombok注解，禁止手写getter/setter

## 模块说明

### backend/bootstrap

启动模块，包含：
- Spring Boot启动类
- 配置文件（application.yml）
- 打包配置

### backend/app

业务模块，包含：
- REST API控制器
- 业务逻辑服务
- 数据访问层（JPA）
- 安全配置
- MCP动态注册中心（McpEndpointRegistry）与客户端测试器（McpClientTester）
- 数据库迁移脚本
- 单元测试

### backend/common

通用模块，包含：
- 通用工具类（Result, JwtUtil）
- 常量定义
- 异常类
- 通用实体

## 测试

### 运行后端测试

```bash
cd backend
mvn test

# 生成测试报告
mvn jacoco:report
```

### 运行前端测试

```bash
cd frontend
pnpm test

# 生成覆盖率报告
pnpm coverage
```

## 外部数据源配置

系统中的业务数据源使用完整 JDBC 配置，不读取 `application-*.yml` 中平台自身的 `spring.datasource`：

- `jdbcUrl`：完整 JDBC URL，例如 `jdbc:postgresql://192.168.31.112:5432/workflow_db`
- `driverClassName`：JDBC 驱动类名，例如 `org.postgresql.Driver`
- `username` / `password`：目标数据库账号和密码
- `driverPath`：可选，服务器本地 JDBC 驱动 JAR 的完整路径

配置 `driverPath` 时，测试连接和 SQL 执行会从指定 JAR 动态加载 `driverClassName`；未配置时，驱动类必须已包含在应用类路径中。

## 数据库

使用SQLite数据库，数据文件存储在项目根目录的`data`文件夹中。

### 数据库迁移

迁移脚本位于 `backend/app/src/main/resources/db/migration/`，当前使用 Hibernate ddl-auto=update 自动建表。

### 默认数据

应用启动时会自动创建默认管理员用户。

## 贡献指南

1. Fork本项目
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送分支 (`git push origin feature/amazing-feature`)
5. 创建Pull Request

## 许可证

[MIT](LICENSE)

## 维护者

- czh

## 更新日志

### v1.2.0 (2026-08-13)

- 工具版本管理：支持查看历史版本内容，删除指定版本（发布版本受保护）
- 工具调用日志：自动记录每次MCP调用的参数、结果、耗时和成功状态，支持多条件过滤查询
- API Key 访问控制：支持为MCP端点配置独立的访问密钥，一个Key可关联多个Endpoint
- MCP客户端必须在请求头携带 X-API-Key 才能访问MCP服务端点

### v1.1.0 (2026-08-10)

- 添加MCP端点动态配置功能（CRUD + 发布/停止/测试）
- 升级至 Spring Boot 4.1.0 + Spring AI 2.0.0
- 前端App Shell布局（侧边栏菜单 + 业务内容区）
- MCP端点测试功能（以客户端身份连接并获取工具集）

### v1.0.0 (2026-08-10)

- 初始版本发布
- 基础用户认证功能
- 前端基础框架搭建
- Docker部署支持

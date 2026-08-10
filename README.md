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
│   │   ├── pages/           # 页面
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

MCP端点基础路径为 `http://localhost:8080/mcp`，按配置路径自动拼接。

## 功能特性

- [x] 用户登录（JWT认证）
- [x] 多语言支持（中/英文）
- [x] 响应式界面设计（App Shell：侧边栏 + 业务内容区）
- [x] 完整的错误处理
- [x] MCP端点动态配置（增删改查）
- [x] MCP端点发布/停止（动态注册到Spring AI MCP Server）
- [x] MCP端点测试（以客户端身份连接并获取工具集）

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

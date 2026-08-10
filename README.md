# MCP工具管理平台

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.0-green.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.4-blue.svg)](https://vuejs.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

一个现代化的MCP（Model Context Protocol）工具管理平台，用于管理和配置MCP工具。

## 技术栈

### 后端

- **框架**: Spring Boot 3.4.0 + Spring AI 1.0.0-M6
- **数据库**: SQLite
- **数据访问**: Spring Data JPA
- **安全**: Spring Security + JWT
- **数据库迁移**: Flyway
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
mcp-platform/
├── backend/              # 后端服务
│   ├── bootstrap/        # 启动模块
│   ├── app/             # 业务模块
│   │   ├── src/main/java/com/trs/
│   │   │   ├── config/      # 配置类
│   │   │   ├── controller/  # 控制器
│   │   │   ├── entity/      # 实体类
│   │   │   ├── repository/  # 数据访问层
│   │   │   ├── security/    # 安全配置
│   │   │   └── service/     # 业务逻辑层
│   │   └── src/main/resources/
│   │       └── db/migration/  # Flyway迁移脚本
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

# 打包
mvn clean package

# 启动应用
cd bootstrap
mvn spring-boot:run
```

后端服务将运行在 http://localhost:8080/api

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

启动后端服务后，访问 http://localhost:8080/api/swagger-ui.html 查看API文档。

## 功能特性

- [x] 用户登录（JWT认证）
- [x] 多语言支持（中/英文）
- [x] 响应式界面设计
- [x] 完整的错误处理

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
- Flyway迁移脚本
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

使用Flyway进行数据库版本管理，迁移脚本位于：
- `backend/app/src/main/resources/db/migration/`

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

### v1.0.0 (2026-08-10)

- 初始版本发布
- 基础用户认证功能
- 前端基础框架搭建
- Docker部署支持

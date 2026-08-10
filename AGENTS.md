# MCP工具管理平台 - 代理规范

## 项目信息

- **项目名称**: MCP工具管理平台
- **项目路径**: /data/mcp_server
- **维护者**: czh
- **创建日期**: 2026-08-10

## 技术栈版本

### 后端

- JDK: 21
- Spring Boot: 3.4.0
- Spring AI: 1.0.0-M6
- Maven: 3.9.16
- SQLite: 3.45.2.0

### 前端

- Node.js: 20+
- Vue: 3.4.21
- TypeScript: 5.4.5
- pnpm: 8+

## 环境变量配置

### JDK和Maven路径

```bash
# Windows环境变量
JAVA_HOME=D:\j2ee\jdk-21
MAVEN_HOME=D:\opentools\apache\maven\apache-maven-3.9.16
```

### Maven私服配置

```xml
<!-- settings.xml -->
<repository>
    <id>kypublic</id>
    <url>http://192.168.0.6:8081/nexus/content/groups/kypublic/</url>
</repository>
```

## 代码规范

### Java开发规范

1. **使用Lombok注解**
   - 使用`@Data`替代getter/setter
   - 使用`@Builder`创建构建器
   - 禁止手动编写getter/setter方法

2. **类和方法注释**
   - 所有类必须添加JavaDoc
   - @author使用当前系统用户名
   - 公共方法必须添加参数和返回值说明

3. **命名规范**
   - 类名：大驼峰命名法
   - 方法名：小驼峰命名法
   - 包名：全小写

### 前端开发规范

1. **界面风格参考 DESIGN.md**
   - 所有前端界面必须严格按照 `DESIGN.md` 中定义的设计规范实现
   - 色彩系统、字体系统、间距系统、圆角、阴影等必须遵循 DESIGN.md 的定义
   - 组件样式（按钮、输入框、卡片、表格、导航栏、侧边栏等）必须符合 DESIGN.md 规范
   - 布局规范、动画过渡、表单规范、图标规范必须参考 DESIGN.md
   - 必须支持深色模式切换
   - 必须符合无障碍设计（WCAG 2.1 AA 标准）

2. **使用Tailwind CSS**
   - 优先使用配置好的设计系统（tailwind.config.js 中的主题）
   - 保持一致的间距和尺寸
   - 确保响应式适配良好

3. **TypeScript规范**
   - 启用严格模式
   - 禁止使用 `any` 类型
   - 使用接口定义数据模型

### Git分支规范

**禁止在main分支上直接提交代码！**

必须遵循以下流程：

1. 从main分支创建功能分支
   ```bash
   git checkout -b feature/xxx
   ```

2. 在功能分支上开发

3. 提交代码审查（PR）

4. 审查通过后合并到main分支

### 提交信息格式

```
<type>: <subject>

<body>
```

类型：
- **feat**: 新功能
- **fix**: Bug修复
- **docs**: 文档更新
- **style**: 代码格式（不影响功能）
- **refactor**: 代码重构
- **test**: 测试相关
- **chore**: 构建过程或辅助工具的变动

## 代理工作流程

### 1. 需求分析

- 理解用户意图
- 评估工作量
- 创建任务清单

### 2. 代码生成

- **测试先行**：先写测试，再写实现
- **遵循规范**：严格按照代码规范
- **注释要求**：类和公共方法必须有JavaDoc

### 3. 代码审查

- 确保代码可以编译
- 确保测试通过
- 检查代码风格

### 4. 提交代码

- 创建功能分支
- 提交到功能分支
- 通知用户进行代码审查

## 常用命令

### 后端

```bash
# 编译
cd backend
mvn clean compile

# 测试
mvn test

# 打包
mvn clean package

# 运行
mvn spring-boot:run -pl bootstrap
```

### 前端

```bash
# 安装依赖
cd frontend
pnpm install

# 开发模式
pnpm dev

# 测试
pnpm test

# 构建
pnpm build
```

### Docker

```bash
cd docker

# 构建镜像
docker-compose build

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

## 项目结构说明

```
mcp_server/
├── backend/
│   ├── bootstrap/     # 启动模块
│   ├── app/           # 业务模块
│   └── common/        # 通用模块
├── frontend/          # Vue3前端
├── docs/             # 文档
└── docker/           # Docker配置
```

## 注意事项

1. **不要删除测试代码**
2. **保持向后兼容性**
3. **更新文档时同步更新README.md**
4. **敏感信息使用环境变量**
5. **数据库迁移文件不要修改已执行的版本**

## 联系信息

- 维护者: czh
- 项目路径: /data/mcp_server

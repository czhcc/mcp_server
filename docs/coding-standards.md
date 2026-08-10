# MCP工具管理平台 - 代码规范

## 概述

本文档规定了MCP工具管理平台的代码编写规范，所有开发人员必须遵循。

## Java代码规范

### 1. 基本规范

- 使用JDK 21特性
- 使用UTF-8编码
- 缩进使用4个空格，不使用Tab
- 每行最多120个字符

### 2. 命名规范

- **类名**: 大驼峰命名法 (PascalCase)，如 `UserService`
- **方法名**: 小驼峰命名法 (camelCase)，如 `findByUsername`
- **变量名**: 小驼峰命名法 (camelCase)，如 `userName`
- **常量名**: 全大写，下划线分隔，如 `MAX_RETRY_COUNT`
- **包名**: 全小写，如 `com.trs.service`

### 3. 类和接口

```java
/**
 * 用户服务实现类
 *
 * @author czh
 * @since 2026-08-10
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    // ...
}
```

### 4. Lombok使用

- 使用`@Data`替代getter/setter
- 使用`@Builder`构建器模式
- 使用`@RequiredArgsConstructor`构造函数注入
- 禁止手动编写getter/setter方法

### 5. 注释规范

所有类和公共方法必须添加JavaDoc注释，包含：
- 功能描述
- @author 标签（使用当前系统用户名）
- @since 标签（使用创建日期）
- 参数说明（@param）
- 返回值说明（@return）

### 6. 异常处理

- 使用自定义业务异常`BusinessException`
- 全局异常处理在`GlobalExceptionHandler`中统一处理
- 禁止捕获异常后不做任何处理

## 前端代码规范

### 1. TypeScript规范

- 启用严格模式 (`strict: true`)
- 所有变量和函数参数必须指定类型
- 使用接口定义数据模型
- 禁止使用`any`类型

### 2. Vue组件规范

```vue
<template>
  <!-- 模板内容 -->
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { User } from '@/types'

const user = ref<User>({ id: 0, username: '' })
</script>
```

### 3. 组件命名

- 组件名使用大驼峰命名法
- 文件名与组件名保持一致
- 页面组件放在`pages`目录
- 可复用组件放在`components`目录

### 4. 样式规范

- 使用Tailwind CSS工具类
- 自定义样式写在`<style scoped>`中
- 全局样式在`main.css`中定义

## 数据库规范

### 1. 表名规范

- 使用小写，下划线分隔
- 使用单数形式，如`user`而非`users`
- 主键统一使用`id`

### 2. 字段规范

- 布尔类型使用`enabled`而非`is_enabled`
- 时间戳字段：`created_at`, `updated_at`
- 外键字段：`xxx_id`

### 3. Flyway迁移

- 文件名格式：`V{版本号}__{描述}.sql`
- 版本号使用数字递增，如`V1`, `V2`
- 每个迁移文件只做一件事
- 禁止修改已执行的迁移文件

## Git提交规范

### 1. 分支管理

- **禁止在main分支上直接提交代码**
- 功能开发使用`feature/{功能名}`分支
- Bug修复使用`bugfix/{问题描述}`分支
- 代码审查通过后合并到main分支

### 2. 提交信息格式

```
<type>: <subject>

<body>

<footer>
```

- **type**: feat, fix, docs, style, refactor, test, chore
- **subject**: 简短描述（不超过50字符）
- **body**: 详细说明（可选）
- **footer**: 关联issue（可选）

### 3. 提交示例

```
feat: 添加用户登录功能

- 实现JWT认证
- 添加登录页面
- 添加登出功能

Closes #123
```

## 测试规范

### 1. 后端测试

- 使用JUnit 5 (JUnit Jupiter)
- 测试类名以`Test`结尾
- 测试方法使用`@Test`注解
- 使用AssertJ进行断言
- 测试覆盖率目标：> 80%

### 2. 前端测试

- 使用Vitest + jsdom
- 组件测试使用Vue Test Utils
- 测试文件与源文件同目录或`tests`目录
- 测试文件名以`.spec.ts`结尾

### 3. 测试原则

- 测试代码先于功能代码编写
- 每个功能必须有对应的单元测试
- 测试应独立运行，不依赖外部环境
- 使用Mock隔离外部依赖

## 安全规范

### 1. 认证授权

- 使用JWT进行身份认证
- Token有效期24小时
- 敏感操作需要二次确认
- 密码使用BCrypt加密存储

### 2. 输入验证

- 后端使用`@Valid`进行参数校验
- 前端进行表单验证
- 防止SQL注入（使用参数化查询）
- 防止XSS攻击

### 3. 敏感信息

- 密码等敏感信息不记录日志
- 配置文件中的密钥使用环境变量
- 禁止硬编码密钥

## 性能规范

### 1. 数据库查询

- 使用索引优化查询
- 避免N+1查询问题
- 分页查询使用游标或limit
- 大批量操作使用批量处理

### 2. 缓存使用

- 适当使用缓存减少数据库访问
- 缓存数据设置过期时间
- 缓存更新使用原子操作

### 3. 前端优化

- 按需加载组件
- 图片使用懒加载
- 使用CDN加速静态资源

## 文档规范

### 1. API文档

- 使用Swagger/OpenAPI自动生成
- 每个接口必须有描述
- 参数必须有说明和示例
- 返回值必须有示例

### 2. 注释要求

- 公共API必须有JavaDoc
- 复杂逻辑需要注释说明
- TODO注释必须包含责任人

### 3. README更新

- 新增功能需要更新README
- 配置变更需要更新文档
- 部署步骤需要详细说明

## 代码审查检查清单

### 提交前自检

- [ ] 代码可以正常编译
- [ ] 所有测试通过
- [ ] 没有代码警告
- [ ] 代码符合命名规范
- [ ] 新增代码有对应的测试
- [ ] 注释完整清晰
- [ ] 没有硬编码的敏感信息

### 审查者检查

- [ ] 代码逻辑正确
- [ ] 代码风格一致
- [ ] 没有明显的性能问题
- [ ] 安全性考虑到位
- [ ] 测试覆盖充分
- [ ] 文档更新完整

## 附则

本文档自2026-08-10起生效，如有更新，将另行通知。

**最后更新**: 2026-08-10
**维护人**: czh

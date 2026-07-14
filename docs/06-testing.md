# 测试说明

## 1. 测试环境

| 项目 | 实际环境 |
|---|---|
| 操作系统 | Windows 11 |
| Java 运行时 | JetBrains Runtime 25.0.3，Maven 编译目标 Java 17 |
| Maven | Maven Wrapper 3.9.16 |
| 后端 | Spring Boot 3.3.5 |
| 单元测试 | JUnit 5、Mockito、AssertJ |
| 集成测试 | SpringBootTest、MockMvc、H2 MySQL 模式、Flyway |
| 前端 | Node.js 工作区运行时、Vue TypeScript、ESLint、Vite |

## 2. 测试策略

- 纯算法和设计模式使用快速单元测试。
- Service 业务规则使用 Mockito 隔离数据库。
- 认证、安全和 Flyway 使用 Spring 上下文与 MockMvc 集成测试。
- 前端以严格 TypeScript、ESLint 和生产构建作为首轮质量门禁。
- MySQL V2 演示数据使用 MySQL 函数，不能在 H2 执行，因此 H2 测试将 Flyway 目标设为 V1；V2 需在真实 MySQL 验证。

## 3. 单元测试

| 测试类 | 覆盖内容 | 结果 |
|---|---|---|
| AuthServiceTest | 重复用户名、错误密码 | 2/2 通过 |
| GoalRequestValidationTest | 过去目标日期 | 1/1 通过 |
| PlanGeneratorTest | 生成器选择、过去日期异常 | 2/2 通过 |
| RecommendationStrategyTest | 完成率、时间失衡、注册表扩展 | 3/3 通过 |
| TaskFactoryTest | 工厂选择、考试默认优先级 | 1/1 通过 |
| TaskServiceStateTest | 已完成任务不能重新开始 | 1/1 通过 |
| TaskEventListenerTest | 创建通知、更新目标进度 | 1/1 通过 |
| SubjectOwnershipTest | 他人资源隐藏为不存在 | 1/1 通过 |

## 4. 集成测试

`SmartStudyIntegrationTest` 实际验证：

1. Spring Context 启动。
2. Flyway 校验 V1/V2 并执行 V1 结构迁移。
3. 注册接口写入用户。
4. 登录接口返回非空 Token。
5. 带 Token 访问 `/api/auth/me` 成功。
6. 普通用户访问 `/api/admin/dashboard` 返回 403。

## 5. 实际执行结果

以下结果均为 2026-07-12 实际执行，不是预期或伪造结果。

### 后端测试

```text
命令：backend\mvnw.cmd test
结果：BUILD SUCCESS
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
```

增加状态、日期和越权测试后执行最终打包：

```text
命令：backend\mvnw.cmd package
结果：BUILD SUCCESS
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
产物：backend/target/smart-study-backend-1.0.0.jar
```

### 前端验证

```text
命令：vue-tsc -b
结果：成功，退出码 0

命令：eslint . --max-warnings=0
结果：成功，退出码 0

命令：vite build --config vite.config.ts
结果：成功，2089 modules transformed
```

Vite 对 ECharts/Element Plus 相关 chunk 给出超过 500 kB 的警告，但没有构建错误。

## 6. 功能测试用例

| 编号 | 场景 | 操作 | 预期 |
|---|---|---|---|
| FT-01 | 注册 | 使用新用户名和邮箱注册 | 返回用户 VO，不返回密码 |
| FT-02 | 重复注册 | 重复用户名 | 返回业务错误 |
| FT-03 | 权限 | 普通用户访问管理员接口 | HTTP 403 |
| FT-04 | 学科隔离 | 用户访问他人学科 ID | HTTP 404 |
| FT-05 | 计划生成 | 有效目标、日期、学科 | 生成计划、阶段、任务和通知 |
| FT-06 | 任务完成 | 填写反馈 | 任务完成、记录写入、进度和通知更新 |
| FT-07 | 推荐去重 | 连续生成相同未过期推荐 | 不重复插入 |
| FT-08 | 空状态 | 新用户访问分析 | 返回零值/空数组，前端显示空状态 |

## 7. 已知限制

- 当前执行环境没有 Docker 命令，因此尚未实际启动 MySQL 容器。
- H2 不能执行 V2 的 MySQL `DATE_ADD` 演示数据，真实 MySQL 迁移需在 Docker 可用环境补测。
- 尚未引入 Playwright/Cypress，前端首轮采用静态检查和生产构建验证。
- 大型 ECharts/Element Plus chunk 可在后续通过按需导入和 manualChunks 优化。


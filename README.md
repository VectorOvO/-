# 基于用户学习行为分析的智能学习规划系统

英文名称：Smart Study Planning System

本项目是面向本科《软件设计与体系结构》课程设计的前后端分离系统。它围绕“目标—计划—任务—学习记录—数据分析—个性化建议”形成完整学习闭环。系统的智能推荐由可解释的业务规则和策略算法实现，不调用外部大模型，也不伪装成机器学习模型。

## 功能介绍

- 用户注册、登录、JWT 认证、BCrypt 密码散列、角色权限与个人资料。
- 学科管理：当前水平、目标水平、薄弱程度、颜色和排序。
- 学习目标：考研、四六级、课程考试和通用目标，支持完整状态流转。
- 自动计划：根据剩余天数、每日时间、学科权重和薄弱度动态生成阶段和任务。
- 学习任务：分页筛选、今日任务、临期/延期任务、状态流转和完成反馈。
- 学习记录：按日期和学科管理，关联任务时自动重算实际用时。
- 数据分析：学习趋势、学科占比、任务状态、周完成率、目标进度和学科排行。
- 智能推荐：完成率、时间失衡、延期压力、截止日期、疲劳和正确率六类规则。
- 站内通知：任务完成、计划生成、推荐生成等消息。
- 管理员：用户启停、总体统计、推荐阈值配置和基础运行状态。

## 项目亮点

1. 核心数据全部来自真实数据库接口，不依赖前端静态模拟数据。
2. 推荐结果包含策略编码、建议、原因、优先级和有效期，可解释、可答辩。
3. 策略、工厂、模板方法、观察者和 Spring 单例五种模式对应真实业务。
4. 用户资源由服务层按当前用户 ID 查询，避免水平越权。
5. Flyway 提供可直接展示的完整演示数据，首次启动后图表不为空。
6. H2 测试不依赖 MySQL，MySQL 8 用于实际运行和完整演示数据迁移。

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端 | Java 17、Spring Boot 3.3.5、Spring Web、Spring Security、JWT、Validation |
| 持久层 | MyBatis-Plus 3.5.7、MySQL 8.4、Flyway、H2（测试） |
| API | REST、springdoc-openapi 2.6.0、Swagger UI |
| 测试 | JUnit 5、Mockito、MockMvc、AssertJ |
| 前端 | Vue 3.5.12、Vite 5.4.10、TypeScript 5.6.3、Pinia、Vue Router |
| UI/图表 | Element Plus 2.8.7、ECharts 5.5.1 |
| 部署 | Maven Wrapper、npm、Docker Compose |

## 系统架构

```mermaid
flowchart LR
    B[浏览器] --> V[Vue 3 前端]
    V -->|REST / JWT| C[Spring MVC Controller]
    C --> S[业务 Service]
    S --> M[MyBatis-Plus Mapper]
    M --> DB[(MySQL 8)]
    S --> E[领域事件与规则引擎]
```

后端采用按业务模块划分的模块化单体。模块内部遵循 Controller、Service、Mapper 三层结构，接口输入使用 DTO，接口输出使用 VO，数据库 Entity 不直接返回前端。

## 关键目录

```text
smart-study-system/
├── AGENTS.md
├── PLANS.md
├── README.md
├── docker-compose.yml
├── backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/java/com/smartstudy/
│       ├── common/ auth/ user/ subject/ goal/
│       ├── plan/ task/ record/ recommendation/
│       └── analytics/ notification/ admin/ systemconfig/
├── frontend/
│   ├── package.json
│   └── src/
│       ├── api/ components/ layouts/ router/ stores/
│       └── views/
├── docs/
└── smoke-test.ps1
```

## 环境要求

- JDK 17 或更高版本，编译目标固定为 Java 17。
- Docker Desktop 与 Docker Compose，用于启动 MySQL 8。
- Node.js 20 或更高版本、npm 10 或更高版本。
- Windows PowerShell、macOS Terminal 或 Linux Shell。

## 环境变量

复制根目录 `.env.example` 为 `.env`，按需修改：

```dotenv
MYSQL_DATABASE=smart_study
MYSQL_USER=smartstudy
MYSQL_PASSWORD=smartstudy123
MYSQL_ROOT_PASSWORD=root123456
JWT_SECRET=replace-with-at-least-32-characters-in-production
VITE_API_BASE_URL=http://localhost:8080/api
```

开发配置存在可运行默认值，但生产环境必须替换 JWT 密钥、数据库密码并删除演示账号。

## 启动步骤

### 1. 启动 MySQL

```powershell
cd smart-study-system
docker compose up -d
docker compose ps
```

MySQL 健康后，后端启动时 Flyway 会自动执行：

- `V1__init_schema.sql`：创建表、索引、约束和外键。
- `V2__demo_data.sql`：插入课程答辩演示数据。

### 2. 启动后端

Windows：

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

macOS/Linux：

```bash
cd backend
./mvnw spring-boot:run
```

### 3. 启动前端

```powershell
cd frontend
npm install
npm run dev
```

## 演示账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 普通用户 | `demo` | `Demo@123456` |
| 管理员 | `admin` | `Admin@123456` |

这些账号仅用于开发和课程答辩。生产部署必须删除、禁用或修改演示账号及密码。

## 访问地址

- 前端：http://localhost:5173
- 后端：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html
- OpenAPI JSON：http://localhost:8080/v3/api-docs

## 构建和测试

后端测试：

```powershell
cd backend
.\mvnw.cmd test
```

后端生产包：

```powershell
.\mvnw.cmd package
java -jar target/smart-study-backend-1.0.0.jar
```

前端检查与构建：

```powershell
cd frontend
npm run type-check
npm run lint
npm run build
```

接口冒烟：

```powershell
cd smart-study-system
.\smoke-test.ps1
```

## 核心演示顺序

1. 使用 demo 登录，展示仪表盘真实统计和图表。
2. 创建学科与目标，生成计划，查看阶段与自动任务。
3. 在今日任务中开始并完成任务，填写用时和正确率。
4. 刷新目标进度、通知和学习记录，生成推荐。
5. 使用 admin 登录，展示用户管理、系统统计和规则阈值配置。

## 安全说明

- 密码只保存 BCrypt 散列，VO 永不返回 `password_hash`。
- JWT 通过 `Authorization: Bearer <token>` 传递，密钥可由环境变量注入。
- 管理员路径和方法使用角色校验。
- 用户资源通过用户 ID 与资源 ID 联合查询，不信任前端传入的用户 ID。
- MyBatis 参数绑定降低 SQL 注入风险；Vue 默认文本插值降低 XSS 风险。
- 全局异常响应不包含服务器堆栈和数据库敏感信息。

## 常见问题

### 后端连接 MySQL 失败

先运行 `docker compose ps`，确认容器状态为 healthy；再检查 `.env` 和 `application.yml` 的数据库用户名、密码及 3306 端口占用。

### Flyway 提示历史不一致

开发数据不需要保留时可停止容器并删除命名卷后重新启动。不要在生产数据库随意删除 Flyway 历史表。

### 登录后立即返回 401

检查 JWT 密钥长度不少于 32 个字符、浏览器请求是否带 `Authorization`，并确认用户状态是 `ENABLED`。

### 前端接口地址错误

开发环境默认使用 Vite `/api` 代理；独立部署时设置 `VITE_API_BASE_URL` 后重新构建。

### 为什么没有调用 AI 大模型

本课程设计强调可解释的软件架构。推荐由规则策略实现，可审计、可测试，也不会产生外部 API 成本。后续可在保持策略接口不变的前提下新增模型策略。

## 截图占位说明

课程报告可在成功启动后补充以下截图：登录页、学习仪表盘、自动计划阶段、任务完成反馈、数据分析、智能推荐、管理员控制台和 Swagger。建议统一使用 1440×900 或更高分辨率截图。

更完整的需求、架构、数据库、设计模式、API、测试与答辩材料见 [docs](./docs)。


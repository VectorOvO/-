# 系统架构设计

## 1. 总体架构

系统采用 Vue 与 Spring Boot 前后端分离、MySQL 持久化的模块化单体架构。它不是微服务：所有业务模块部署为一个后端进程，共享事务和数据库，但代码按业务边界组织。

```mermaid
flowchart TB
    subgraph Client[表现层]
        Browser[桌面浏览器]
        Vue[Vue 3 + Element Plus + ECharts]
    end
    subgraph Server[模块化单体 Spring Boot]
        Security[JWT / Spring Security]
        Controller[Controller + DTO Validation]
        Service[业务 Service]
        Pattern[策略 / 工厂 / 模板 / 事件]
        Mapper[MyBatis-Plus Mapper]
    end
    subgraph Data[数据层]
        MySQL[(MySQL 8)]
        Flyway[Flyway V1/V2]
    end
    Browser --> Vue
    Vue -->|HTTPS REST| Security
    Security --> Controller --> Service
    Service --> Pattern
    Service --> Mapper --> MySQL
    Flyway --> MySQL
```

## 2. 前后端交互

前端 Axios 使用 `/api` 作为统一前缀，请求拦截器添加 `Bearer Token`。后端返回统一的 `code/message/data/timestamp`。业务成功以 `code=0` 表示；HTTP 401、403、404、409、500 分别对应身份、权限、资源、冲突和服务器异常。

## 3. 后端模块

```mermaid
flowchart LR
    Common[common<br/>响应/异常/安全/配置]
    Auth[auth/user]
    Learning[subject/goal/plan/task/record]
    Insight[analytics/recommendation]
    Support[notification/systemconfig/admin]
    Common --> Auth
    Common --> Learning
    Learning --> Insight
    Insight --> Support
    Learning --> Support
```

- `common`：统一响应、异常、安全过滤器、MyBatis 插件。
- `auth/user`：认证、密码、用户资料和角色。
- `subject/goal/plan/task/record`：学习闭环核心。
- `recommendation/analytics`：规则推荐和数据库聚合分析。
- `notification/admin/systemconfig`：事件通知、管理端和阈值配置。

## 4. 三层架构

| 层 | 职责 | 禁止事项 |
|---|---|---|
| Controller | REST 映射、DTO 校验、调用 Service、包装响应 | 编写状态机、直接访问 Mapper |
| Service | 事务、业务规则、归属校验、DTO/VO 转换、事件发布 | 返回密码或数据库实体给前端 |
| Mapper | CRUD、条件查询、聚合 SQL | 堆积业务状态判断 |

## 5. 技术选型理由

- Spring Boot 3：生态成熟，适合 Java 17 和课程设计演示。
- 模块化单体：部署简单、事务明确，避免课程规模下的微服务复杂度。
- MyBatis-Plus：保留 SQL 可控性的同时减少普通 CRUD 样板代码。
- Flyway：数据库结构与演示数据可重复创建、可追踪。
- JWT：适合前后端分离，无需服务端会话存储。
- Vue 3 + TypeScript：组件化、类型约束、开发体验稳定。
- Element Plus + ECharts：适合快速构建中文管理界面和数据图表。

## 6. 部署结构

```mermaid
flowchart LR
    User[用户浏览器 :5173] --> Front[Vite 开发服务器或静态站点]
    Front --> Back[Spring Boot :8080]
    Back --> DB[(MySQL Docker :3306)]
```

生产环境可以将 `frontend/dist` 部署到 Nginx，将 `/api` 反向代理到 Spring Boot。数据库只对后端网络开放。

## 7. 关键时序图

### 7.1 登录

```mermaid
sequenceDiagram
    actor U as 用户
    participant V as Vue
    participant A as AuthController
    participant S as AuthService
    participant DB as UserMapper
    U->>V: 输入用户名和密码
    V->>A: POST /api/auth/login
    A->>S: login(request)
    S->>DB: 按用户名查询
    DB-->>S: 用户与 BCrypt 散列
    S->>S: 校验密码和状态，生成 JWT
    S-->>V: Token + UserVO
    V->>V: Pinia/localStorage 持久化
```

### 7.2 自动生成计划

```mermaid
sequenceDiagram
    participant V as Vue
    participant C as PlanController
    participant S as PlanService
    participant F as PlanGeneratorFactory
    participant G as AbstractLearningPlanGenerator
    participant TF as TaskFactory
    participant DB as Mapper
    V->>C: POST /api/plans/generate
    C->>S: generate(request)
    S->>DB: 查询目标、学科和权重
    S->>F: get(goalType)
    F-->>S: 具体计划生成器
    S->>G: generate(context)
    G-->>S: 计划蓝图
    S->>DB: 保存计划与阶段
    loop 每个基础任务
        S->>TF: creator(taskType)
        TF-->>S: StudyTask
        S->>DB: 保存任务
    end
    S->>DB: 创建计划成功通知
    S-->>V: 阶段数、任务数和摘要
```

### 7.3 完成任务

```mermaid
sequenceDiagram
    participant V as Vue
    participant T as TaskService
    participant DB as Mapper
    participant E as Spring EventPublisher
    participant N as NotificationListener
    participant G as GoalProgressListener
    participant R as RecommendationListener
    V->>T: 完成任务反馈
    T->>DB: 更新任务并写学习记录
    T->>E: 发布 TaskCompletedEvent
    E->>N: 创建通知
    E->>G: 重算目标进度
    E->>R: 执行推荐引擎
    T-->>V: TaskVO
```

## 8. 事务边界

注册、资料修改、目标关系维护、计划生成、任务完成、学习记录同步和配置更新均由 Service 方法使用事务。任务完成事件在当前事务中同步执行，保证演示环境的业务闭环即时可见；推荐监听器对非关键失败记录警告，避免影响任务完成主流程。


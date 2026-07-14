# Smart Study Planning System 工程规范

## 项目目标
面向本科《软件设计与体系结构》课程设计，交付可运行、可演示、可解释的智能学习规划系统。智能能力采用规则与策略算法，不调用外部大模型。

## 技术栈
- 后端：Java 17、Spring Boot 3.3.5、Spring Security、JWT、MyBatis-Plus、Flyway、MySQL 8、H2、JUnit 5。
- 前端：Vue 3、Vite 5、TypeScript、Pinia、Vue Router、Axios、Element Plus、ECharts。
- 部署：Docker Compose MySQL；前后端分别启动。

## 目录与命名
- 后端根包 `com.smartstudy`，按业务模块分包；模块内使用 controller/service/mapper/entity/dto/vo。
- Java 类 PascalCase，方法/变量 camelCase，常量 UPPER_SNAKE_CASE，数据库 snake_case。
- 前端组件 PascalCase，组合函数 `useXxx`，API 文件按业务命名。

## 三层架构约束
- Controller：协议适配、参数校验、身份解析，不编写核心业务。
- Service：业务规则、事务、归属校验、DTO/VO 转换。
- Mapper：持久化与聚合 SQL，不承载业务状态机。

## DTO、Entity、VO
- DTO 仅用于接口输入，配合 Jakarta Validation。
- Entity 仅用于持久化，禁止直接返回前端。
- VO 用于稳定输出；敏感字段（密码散列）永不进入 VO。

## 接口规范
- 前缀 `/api`；统一返回 `{code,message,data,timestamp}`。
- JWT 使用 `Authorization: Bearer <token>`。
- 资源操作必须基于当前用户 ID 查询；管理员接口使用 `ROLE_ADMIN`。
- 分页默认 1/10，最大 100。

## 测试要求
- 设计模式与关键状态机必须有单元测试。
- 安全、登录、Flyway、越权访问必须有集成测试。
- 前端提交前运行 `npm run lint`、`npm run type-check`、`npm run build`。

## 禁止事项
- 禁止明文密码、生产 JWT 密钥入库、Entity 直接输出、核心 TODO/空实现。
- 禁止微服务、Redis、MQ、外部大模型、Android 及无业务意义的过度抽象。

## 构建与启动
```bash
docker compose up -d
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```


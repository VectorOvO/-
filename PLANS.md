# 实施计划与最终进度

> 最后更新：2026-07-12（Asia/Shanghai）

## 阶段状态

- [x] 阶段 1：工作区审计、工程规范、版本与目录确定。
- [x] 阶段 2：数据库迁移、认证授权、统一响应、异常处理与基础模块。
- [x] 阶段 3：目标—计划—任务—记录核心闭环与五种设计模式。
- [x] 阶段 4：分析、推荐、通知、管理员与演示数据。
- [x] 阶段 5：Vue 页面、状态管理、路由守卫与真实 API 对接。
- [x] 阶段 6：测试、README、8 份课程文档、脚本、前后端构建与交付核验。

## 已完成内容

### 工程与基础设施

- 完整工程位于 `smart-study-system/`，没有覆盖工作区根目录原有 Spring 骨架。
- 已创建 `AGENTS.md`、`README.md`、`.env.example`、`.gitignore`、`docker-compose.yml`。
- 已提供 Maven Wrapper、npm `package-lock.json`、PowerShell 启动辅助脚本和接口冒烟脚本。
- 后端版本锁定 Spring Boot 3.3.5、Java 17 编译目标、MyBatis-Plus 3.5.7、Flyway、JWT、MySQL 8、H2。
- 前端版本锁定 Vue 3.5.12、Vite 5.4.10、TypeScript 5.6.3、Element Plus 2.8.7、ECharts 5.5.1。

### 后端

- 统一响应、分页、全局异常、Validation、CORS、JWT 过滤器、401/403 JSON 响应。
- 注册、登录、BCrypt、账号状态检查、资料和密码修改、角色权限。
- 学科、目标、计划、任务和学习记录完整核心业务。
- 自动计划动态阶段、学科权重/薄弱度时间分配、自动任务生成。
- 完成任务写学习记录、发布事件、更新目标进度、创建通知并触发推荐。
- 数据库真实聚合分析、六条推荐规则、去重与推荐状态。
- 通知中心、管理员用户管理、统计和规则配置。
- Controller/Service/Mapper 三层、DTO/Entity/VO 分离；管理员配置也使用专用 VO。

### 五种设计模式

- 策略模式：`recommendation/strategy` 六种规则与注册表/引擎。
- 工厂模式：`task/factory` 四类任务 Creator 与 TaskFactory。
- 模板方法：`plan/generator` 抽象模板与四种生成器。
- 观察者模式：`task/event` 的 TaskCompletedEvent 与四个监听器。
- 单例思想：Spring 单例 `SystemConfigService` 与 `RecommendationRuleConfigProvider`。

### 数据库

- V1：10 张核心表、目标学科关联表、主外键、唯一/检查约束、索引和乐观锁。
- V2：demo/admin、4 学科、2 目标、完整计划、阶段、任务、学习记录、推荐、通知和阈值。
- 演示密码由应用使用 BCrypt 写入，迁移脚本不保存演示明文密码。

### 前端

- 登录、注册、403、404、主布局。
- 仪表盘、学科、目标、计划、任务/今日任务、完成反馈、学习记录、数据分析、推荐、通知、个人中心。
- 管理员仪表盘、用户管理、系统配置。
- Axios Token、401 处理、Pinia 持久化、路由和管理员守卫、表单、分页、空状态、图表自适应。
- 新增“专注学习”倒计时页面：支持关联今日任务、自由专注、15/25/45/60 分钟快捷时长、开始/暂停/恢复/重置、刷新恢复计时状态，以及完成任务反馈。
- 任务开始入口已接入专注页；提交反馈继续调用真实任务完成接口，并触发学习记录、目标进度、通知和推荐业务闭环。
- 左侧一级菜单由 11 个精简为 7 个，将学科/计划归入“目标与计划”，今日任务归入“任务中心”，记录入口放入工作台，通知入口放入“消息与建议”和顶部工具栏。
- 仪表盘升级为“学习工作台”，集中展示快捷入口、统计、趋势、今日任务、活跃目标和智能建议。
- 增加统一中文枚举映射，任务类型/状态/优先级、目标状态、推荐策略、通知类型、用户角色和运行状态不再直接显示英文编码。
- 侧栏再次按“图标轨道 + 抽屉展开”交互优化：正常状态显示完整品牌与菜单；点击箭头后收为 64 像素图标轨道，内容区同步扩展；鼠标悬停图标轨道时导航从左向右临时展开，鼠标离开后自动收回。该状态通过 `localStorage` 记忆。
- 已接入用户提供的“智学规划”标志：登录页展示完整品牌图，展开侧栏展示紧凑品牌图，收起侧栏显示书本上升箭头图标。
- 根据界面评审再次调整：Logo 固定在最上层的 64 像素顶部栏，侧栏从顶部栏下方开始；白色菜单轨道收起为 60 像素，悬停抽屉宽度限制为 172 像素，并作为覆盖层展开，绝不推动正文内容。
- 最终导航交互调整：顶部栏进一步压缩为 52 像素，仅展示书本上升箭头品牌图；收起时图标轨道固定不动，悬停时在轨道右侧滑出独立白色面板，菜单文字在原图标同一行的后方显示，从根源避免宽度变化带来的悬停闪烁。
- 进一步采用纯悬停简约导航：移除“展开导航栏”按钮及固定展开模式；顶部品牌图缩小为无文字的图形标识，左侧始终保持 60 像素白色图标轨道。
- 已恢复本地运行环境并实测：MySQL 3306、Spring Boot 8080、Vite 5173 均可访问；工作台同步完成轻量 UI 收敛，采用白色基底、低对比边框、轻阴影和统一蓝色强调色。
- 新增 `scripts/start-all.ps1` 和 `scripts/stop-all.ps1`：一条命令自动检查并启动/停止 MySQL、Spring Boot 和 Vite，避免每次重复输入多段环境变量与目录命令。
- 完成全项目代码格式化：前端使用 Prettier 3.5.3 统一 Vue/TypeScript/CSS 换行与缩进；后端使用 Eclipse JDT Formatter 2.24.1 处理 119 个 Java 文件，避免 Java 25 与 Google Java Format 内部 API 不兼容问题。格式化不改变业务逻辑。
- 格式化后验证：前端 `pnpm run type-check`、`pnpm run lint`、`pnpm run build` 全部成功；后端 `mvnw.cmd clean test` 成功，13 个测试全部通过。

### 文档

- README：简介、亮点、架构、启动、账号、地址、命令、安全与 FAQ。
- `docs/01` 至 `docs/08`：需求、架构、数据库、设计模式、API、测试、答辩和报告初稿。
- Mermaid 架构图、模块图、时序图、ER 图和设计模式类图。

## 实际验证结果

### 后端

1. `mvnw.cmd test`：`BUILD SUCCESS`，10 个测试通过。
2. 增加目标日期、任务状态和越权测试后，`mvnw.cmd package`：`BUILD SUCCESS`，13 个测试通过。
3. 最终执行 `mvnw.cmd clean package`：`BUILD SUCCESS`，从空 target 编译 110 个主源码文件和 9 个测试源码文件，13/13 测试通过。
4. 可执行产物：`backend/target/smart-study-backend-1.0.0.jar`。
5. H2 集成测试实际启动 Spring Context、执行 Flyway V1、验证注册、登录 Token、受保护接口和普通用户被管理员接口拒绝。

### 前端

1. `vue-tsc -b`：成功，退出码 0。
2. `eslint . --max-warnings=0`：成功，退出码 0。
3. `vite build --config vite.config.ts`：成功，转换 2089 个模块并生成 `frontend/dist`。
4. Vite 仅提示 ECharts/Element Plus 大 chunk 警告，不影响构建和运行。
5. 完整 `frontend/package-lock.json` 已由 npm 10.9.0 在干净临时目录解析生成。
6. 本轮体验改进后再次执行 `pnpm run type-check`：成功，退出码 0。
7. 本轮体验改进后再次执行 `pnpm run lint`：成功，退出码 0。
8. 本轮体验改进后执行 `pnpm run build`：成功，转换 2093 个模块并重新生成 `frontend/dist`；仅保留既有的大 chunk 警告。
9. 已在本地浏览器实际登录 demo 账号，验证精简后的中文工作台可以加载真实统计数据；实际进入专注页并验证倒计时开始、运行和暂停状态切换。
10. 本轮实际参考洛谷题库页面的图标轨道布局，已在本地浏览器验证 64 像素收起轨道、图标可见性、内容区同步扩展和品牌图显示；生产构建成功。

### 脚本

- `smoke-test.ps1`：PowerShell 语法解析成功。
- `scripts/start-dev.ps1`：PowerShell 语法解析成功。

## 重要架构决策

1. 采用模块化单体：课程规模下部署简单、事务可靠，同时保留模块边界。
2. 输入 DTO、持久化 Entity、输出 VO 明确分离，敏感字段不进入输出模型。
3. 服务端从 JWT 安全上下文获取用户 ID，以资源 ID + 用户 ID 防止水平越权。
4. 推荐是可解释规则系统，不是机器学习，不调用外部大模型。
5. 规则阈值来自 `system_config`，由 Spring 单例配置服务缓存。
6. MySQL 演示环境使用物理外键保证一致性；高频查询字段建立组合索引。
7. 根目录原项目不修改，完整交付固定在 `smart-study-system/`。

## 已知限制

- 本机已安装并验证 MySQL 8.4，本地使用 `scripts/start-local-mysql.ps1` 启动；该实例目前不是 Windows 自动启动服务，电脑重启后需重新运行脚本。
- H2 不支持 V2 使用的 MySQL `DATE_ADD`，因此 H2 集成测试把 Flyway 目标设为 V1；完整 V2 已在本机 MySQL 8.4 启动时执行并用于 demo 登录与仪表盘验证。
- 前端未加入项目内 Playwright/Cypress 自动化测试，当前以 TypeScript、ESLint、生产构建和本地浏览器实际操作验证。
- ECharts 和 Element Plus 形成较大首屏 chunk，后续可通过按需导入和 manualChunks 优化。
- JWT 没有独立黑名单；修改密码后旧 Token 在过期前仍有效，但禁用用户会被过滤器实时拒绝。

## 在有 Docker 的环境继续验证

1. `docker compose up -d`。
2. `cd backend && .\mvnw.cmd spring-boot:run`。
3. `cd frontend && npm install && npm run dev`。
4. 在项目根目录运行 `.\smoke-test.ps1`。
5. 截图登录、仪表盘、计划、任务反馈、推荐、管理员和 Swagger 页面用于报告。

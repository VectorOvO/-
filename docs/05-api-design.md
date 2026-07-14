# REST API 设计

## 1. 接口规范

- 基础路径：`/api`。
- JSON 字段采用 camelCase，数据库字段采用 snake_case。
- 创建使用 POST，查询使用 GET，完整修改使用 PUT，删除使用 DELETE，业务动作使用 POST 子资源。
- 日期格式 `yyyy-MM-dd`，日期时间格式为 ISO-8601。
- 分页参数 `page` 从 1 开始，`size` 最大 100。

## 2. 认证方式

登录成功后，客户端在请求头携带：

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

JWT 包含用户 ID、用户名、角色、签发和过期时间。过滤器解析后再次查询用户状态，被禁用用户即使 Token 未过期也不能继续访问。

## 3. 统一响应

```json
{
  "code": 0,
  "message": "操作成功",
  "data": {},
  "timestamp": "2026-07-12T09:30:00"
}
```

分页数据：

```json
{
  "records": [],
  "page": 1,
  "size": 10,
  "total": 25,
  "pages": 3
}
```

## 4. 错误码

| code | HTTP | 含义 |
|---:|---:|---|
| 4000 | 400 | 业务规则错误 |
| 4001 | 400 | 参数校验失败 |
| 4010 | 401 | 未登录或 Token 失效 |
| 4011 | 400 | 用户名或密码错误 |
| 4030 | 403 | 无权限 |
| 4031 | 400 | 用户被禁用 |
| 4040 | 404 | 资源不存在或不属于当前用户 |
| 4090 | 409 | 数据约束冲突 |
| 4091 | 400 | 用户名已存在 |
| 4092 | 400 | 邮箱已使用 |
| 5000 | 500 | 未知服务器错误 |

## 5. 主要接口

### 5.1 认证

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/auth/register` | 注册 |
| POST | `/auth/login` | 登录并获取 JWT |
| GET | `/auth/me` | 当前用户 |
| PUT | `/auth/profile` | 修改资料 |
| PUT | `/auth/password` | 修改密码 |

### 5.2 学科、目标和计划

| 方法 | 路径 | 说明 |
|---|---|---|
| GET/POST | `/subjects` | 列表/创建学科 |
| PUT/DELETE | `/subjects/{id}` | 编辑/删除学科 |
| GET/POST | `/goals` | 列表/创建目标 |
| GET/PUT | `/goals/{id}` | 详情/编辑目标 |
| POST | `/goals/{id}/{action}` | 激活、恢复、暂停、完成或取消 |
| POST | `/plans/generate` | 自动生成计划 |
| GET | `/plans` | 计划列表 |
| GET | `/plans/{id}` | 计划详情 |
| GET | `/plans/{id}/stages` | 阶段列表 |
| GET | `/plans/{id}/tasks` | 计划任务 |

### 5.3 任务与记录

| 方法 | 路径 | 说明 |
|---|---|---|
| GET/POST | `/tasks` | 分页查询/创建任务 |
| GET | `/tasks/today` | 今日任务 |
| GET | `/tasks/upcoming` | 七日内截止 |
| GET | `/tasks/overdue` | 延期任务 |
| GET/PUT/DELETE | `/tasks/{id}` | 详情/编辑/删除 |
| POST | `/tasks/{id}/start` | 开始 |
| POST | `/tasks/{id}/complete` | 完成并反馈 |
| POST | `/tasks/{id}/cancel` | 取消 |
| POST | `/tasks/{id}/reopen` | 重开 |
| GET/POST | `/study-records` | 查询/新增记录 |
| PUT/DELETE | `/study-records/{id}` | 编辑/删除记录 |
| GET | `/study-records/recent/{7|30}` | 最近记录 |

### 5.4 分析、推荐与通知

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/analytics/dashboard` | 仪表盘统计 |
| GET | `/analytics/study-trend` | 学习趋势 |
| GET | `/analytics/subject-distribution` | 学科占比 |
| GET | `/analytics/task-statistics` | 任务分布和周完成率 |
| GET | `/analytics/goal-progress` | 目标进度 |
| GET | `/analytics/subject-ranking` | 学科排行 |
| POST | `/recommendations/generate` | 执行规则引擎 |
| GET | `/recommendations` | 推荐列表 |
| POST | `/recommendations/{id}/{action}` | 已读、接受、忽略 |
| GET | `/notifications` | 通知列表 |
| POST | `/notifications/{id}/read` | 单条已读 |
| POST | `/notifications/read-all` | 全部已读 |

### 5.5 管理员

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/admin/dashboard` | 总体统计 |
| GET | `/admin/users` | 分页搜索用户 |
| POST | `/admin/users/{id}/enable` | 启用用户 |
| POST | `/admin/users/{id}/disable` | 禁用用户 |
| GET | `/admin/configs` | 系统配置 |
| PUT | `/admin/configs/{id}` | 修改阈值 |

## 6. 典型请求响应

### 登录

```http
POST /api/auth/login
Content-Type: application/json

{"username":"demo","password":"Demo@123456"}
```

```json
{
  "code": 0,
  "message": "操作成功",
  "data": {
    "token": "eyJ...",
    "tokenType": "Bearer",
    "expiresInSeconds": 86400,
    "user": {"id":1,"username":"demo","nickname":"演示同学","role":"USER"}
  }
}
```

### 生成计划

```json
{"goalId":2,"targetDate":"2026-12-20","dailyMinutes":120}
```

```json
{
  "code": 0,
  "data": {
    "planId": 3,
    "stageCount": 4,
    "taskCount": 36,
    "summary": "已生成4个阶段、36个基础任务，时间分配已结合学科权重与薄弱度。"
  }
}
```

### 完成任务

```json
{"actualMinutes":65,"completionQuality":4,"accuracyRate":78,"difficultyScore":4,"note":"极限题型需要复习"}
```

完成后系统同步写学习记录、发布事件、更新目标进度、创建通知并触发推荐规则。


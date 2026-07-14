# 数据库设计

## 1. 概念设计

核心实体包括用户、学科、目标、计划、阶段、任务、学习记录、推荐、通知和系统配置。目标与学科是多对多；计划属于目标；阶段属于计划；任务可关联目标、计划、阶段和学科；记录可关联任务。

## 2. ER 图

```mermaid
erDiagram
    SYS_USER ||--o{ SUBJECT : owns
    SYS_USER ||--o{ LEARNING_GOAL : owns
    LEARNING_GOAL ||--o{ GOAL_SUBJECT : includes
    SUBJECT ||--o{ GOAL_SUBJECT : selected
    LEARNING_GOAL ||--o{ LEARNING_PLAN : generates
    LEARNING_PLAN ||--o{ PLAN_STAGE : contains
    SYS_USER ||--o{ STUDY_TASK : owns
    LEARNING_PLAN ||--o{ STUDY_TASK : schedules
    PLAN_STAGE ||--o{ STUDY_TASK : groups
    SUBJECT ||--o{ STUDY_TASK : categorizes
    STUDY_TASK ||--o{ STUDY_RECORD : produces
    SUBJECT ||--o{ STUDY_RECORD : measures
    SYS_USER ||--o{ RECOMMENDATION : receives
    SYS_USER ||--o{ NOTIFICATION : receives
```

## 3. 表字段说明

### 3.1 sys_user

保存用户名、BCrypt 散列、昵称、邮箱、角色、状态、学习阶段、每日可用时间、最后登录时间和乐观锁版本。`username`、`email` 唯一。

### 3.2 subject

保存用户自定义学科、分类、目标/当前水平、薄弱度、颜色和排序。`user_id + name` 唯一，水平范围 1—5。

### 3.3 learning_goal 与 goal_subject

目标保存类型、日期、每日分钟、状态和计算进度。关联表保存目标、学科和权重，复合主键防止重复关联。

### 3.4 learning_plan 与 plan_stage

计划记录日期范围、总天数、每日分钟、生成来源和状态。阶段记录顺序、日期范围和阶段目标百分比，`plan_id + stage_order` 唯一。

### 3.5 study_task

保存任务类型、优先级、状态、日期、截止时间、预计/实际分钟、质量、正确率、难度、备注、完成时间和版本。预计分钟必须大于 0。

### 3.6 study_record

保存日期、起止时间、时长、正确率、专注度、难度和备注。时长限制 1—720 分钟。关联任务时，以该任务所有记录之和重算实际用时。

### 3.7 recommendation

保存策略编码、类型、标题、内容、原因、优先级、状态、生成/已读/接受/过期时间。服务层以用户、策略、标题、有效期和状态判断重复。

### 3.8 notification

保存类型、标题、内容、关联资源和已读状态。

### 3.9 system_config

保存配置键、值、值类型、说明和启用状态。推荐阈值通过统一配置服务读取和缓存。

## 4. 索引设计

| 表 | 索引 | 用途 |
|---|---|---|
| subject | `(user_id)`、`(user_id,name)` | 用户学科列表与唯一性 |
| learning_goal | `(user_id,status)`、`target_date` | 活跃目标、截止压力 |
| learning_plan | `user_id`、`goal_id` | 用户计划和目标计划 |
| study_task | `(user_id,planned_date)`、`(user_id,status)`、`subject_id`、`deadline` | 今日、筛选、学科、临期/延期 |
| study_record | `(user_id,study_date)`、`subject_id` | 趋势、连续天数、学科聚合 |
| recommendation | `(user_id,status)`、`expires_at` | 未读与去重 |
| notification | `(user_id,status)` | 未读通知 |

## 5. 约束设计

- 主键使用自增 BIGINT。
- 用户、学科、目标等使用外键保证演示系统的数据一致性。
- 删除目标学科关联与计划阶段使用级联；核心任务和记录不做危险级联删除。
- 进度和正确率用 `DECIMAL(5,2)`，避免浮点持久化误差。
- 日期使用 `DATE`，时间点使用 `DATETIME`，分钟使用整数。
- 用户、目标和任务保留 `version` 乐观锁字段。

## 6. 为什么使用物理外键

课程设计规模较小、单数据库部署，物理外键能直观展示关系并防止孤儿数据。若未来扩展为高吞吐或分库系统，可改为逻辑外键并由应用、数据校验任务和审计保证一致性。

## 7. 迁移与演示数据

- V1 创建完整结构。
- V2 插入 demo/admin、4 个学科、2 个目标、计划与阶段、不同状态任务、最近学习记录、推荐、通知和阈值。
- 密码迁移脚本只保存 BCrypt 形态占位值，启动后由开发初始化器写入 BCrypt 散列。


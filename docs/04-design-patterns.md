# 设计模式应用

## 1. 策略模式：可解释推荐

### 业务背景

不同学习问题的触发指标、阈值和建议内容不同。如果全部写在一个 Service 的连续 `if-else` 中，新增规则会持续修改核心类，难以独立测试。

```mermaid
classDiagram
    class RecommendationStrategy {
      <<interface>>
      +getCode()
      +supports(context)
      +generate(context)
    }
    RecommendationStrategy <|.. CompletionRateRecommendationStrategy
    RecommendationStrategy <|.. StudyBalanceRecommendationStrategy
    RecommendationStrategy <|.. DeadlinePressureRecommendationStrategy
    RecommendationStrategy <|.. FatigueRecommendationStrategy
    RecommendationStrategy <|.. AccuracyRecommendationStrategy
    RecommendationStrategy <|.. OverduePressureRecommendationStrategy
    RecommendationStrategyRegistry --> RecommendationStrategy
    RecommendationEngine --> RecommendationStrategyRegistry
```

代码位置：`backend/src/main/java/com/smartstudy/recommendation/strategy` 与 `recommendation/service/RecommendationEngine.java`。

优点是规则独立、可替换、可测试；Spring 自动注入全部策略，新增策略无需修改旧策略。如果不用策略模式，推荐 Service 会混合指标计算、条件判断和文案生成，违反开闭原则。

## 2. 工厂模式：任务创建

不同任务类型存在不同默认约束：复习任务必须关联学科，考试任务必须有截止时间且优先级不低于 HIGH，里程碑默认高优先级。

```mermaid
classDiagram
    class StudyTaskCreator {<<interface>> +type() +create(command)}
    StudyTaskCreator <|.. DailyTaskCreator
    StudyTaskCreator <|.. ReviewTaskCreator
    StudyTaskCreator <|.. ExamTaskCreator
    StudyTaskCreator <|.. MilestoneTaskCreator
    TaskFactory --> StudyTaskCreator
    TaskService --> TaskFactory
    PlanService --> TaskFactory
```

代码位置：`backend/src/main/java/com/smartstudy/task/factory`。

工厂集中维护类型到创建器的映射，让手工创建任务和计划生成任务共享规则。如果不用工厂，Controller、TaskService 和 PlanService 都会重复类型分支。

## 3. 模板方法：计划生成

所有计划都遵循校验、日期计算、阶段构建、时间分配、任务生成、后处理和摘要构建流程，但阶段名称和比例因目标类型而异。

```mermaid
classDiagram
    class AbstractLearningPlanGenerator {
      +generate(context) PlanBlueprint
      #validateRequest()
      #calculateDateRange()
      #buildStages()*
      #allocateSubjectMinutes()
      #generateStageTasks()
      #postProcess()
      #buildSummary()
    }
    AbstractLearningPlanGenerator <|-- PostgraduateExamPlanGenerator
    AbstractLearningPlanGenerator <|-- CetPlanGenerator
    AbstractLearningPlanGenerator <|-- CourseExamPlanGenerator
    AbstractLearningPlanGenerator <|-- GeneralLearningPlanGenerator
    PlanGeneratorFactory --> AbstractLearningPlanGenerator
```

代码位置：`backend/src/main/java/com/smartstudy/plan/generator`。

模板方法保证算法步骤不会被子类随意打乱，子类只定义变化部分。如果不用模板方法，四种生成器会复制日期校验、时间分配和摘要逻辑，修复缺陷时容易遗漏。

## 4. 观察者模式：任务完成联动

任务完成不仅更新任务，还需要创建记录、通知、目标进度和推荐。如果 TaskService 直接依赖所有后续模块，会形成高耦合的“上帝服务”。

```mermaid
flowchart LR
    TaskService -->|publish| Event[TaskCompletedEvent]
    Event --> StatisticsUpdateListener
    Event --> NotificationCreationListener
    Event --> GoalProgressUpdateListener
    Event --> RecommendationTriggerListener
```

代码位置：`backend/src/main/java/com/smartstudy/task/event`，发布位置在 `TaskService.complete`。

Spring 事件体现观察者思想，TaskService 只声明“任务已完成”。新增积分、成就或审计监听器时无需修改任务状态机。监听器不互相调用，推荐失败只记录警告，避免破坏主流程。

## 5. 单例思想：系统配置

代码位置：

- `systemconfig/service/SystemConfigService.java`
- `systemconfig/service/RecommendationRuleConfigProvider.java`

两个类由 Spring `@Service`/`@Component` 管理，默认作用域是 singleton。配置缓存需要在一个应用实例内保持统一，因此适合单例。没有手写双重检查锁或静态全局对象，因为 Spring 单例具有依赖注入、生命周期管理和测试替换能力；测试可构造 Mock 配置提供者或替换 Bean。

## 6. 模式与测试对应

| 模式 | 测试 |
|---|---|
| 策略 | `RecommendationStrategyTest` |
| 工厂 | `TaskFactoryTest` |
| 模板方法 | `PlanGeneratorTest` |
| 观察者 | `TaskEventListenerTest` |
| 单例配置 | 策略测试中替换配置提供者；集成测试验证容器装配 |

设计模式的目标不是增加类数量，而是隔离真实变化：推荐规则、任务类型、计划类型、完成事件订阅者和全局配置读取。


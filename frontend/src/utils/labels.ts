const labels: Record<string, string> = {
  TODO: "待开始",
  IN_PROGRESS: "进行中",
  COMPLETED: "已完成",
  OVERDUE: "已延期",
  CANCELLED: "已取消",
  DRAFT: "草稿",
  ACTIVE: "进行中",
  PAUSED: "已暂停",
  ENABLED: "已启用",
  DISABLED: "已禁用",
  UNREAD: "未读",
  READ: "已读",
  ACCEPTED: "已接受",
  IGNORED: "已忽略",
  LOW: "低",
  MEDIUM: "中",
  HIGH: "高",
  URGENT: "紧急",
  DAILY: "日常学习",
  REVIEW: "复习巩固",
  EXAM: "模拟考试",
  MILESTONE: "阶段里程碑",
  USER: "普通用户",
  ADMIN: "管理员",
  POSTGRADUATE_EXAM: "考研",
  CET: "大学英语四六级",
  COURSE_EXAM: "课程考试",
  GENERAL: "通用学习",
  TASK_COMPLETED: "任务完成",
  TASK_DEADLINE: "任务截止提醒",
  TASK_OVERDUE: "任务延期提醒",
  RECOMMENDATION: "智能建议",
  PLAN_GENERATED: "计划生成",
  COMPLETION_RATE: "完成率分析",
  STUDY_BALANCE: "学习时间平衡",
  OVERDUE_PRESSURE: "延期压力分析",
  DEADLINE_PRESSURE: "目标截止分析",
  FATIGUE: "疲劳风险分析",
  ACCURACY: "正确率分析",
  UP: "运行正常",
};

export function zhLabel(value?: string | null): string {
  if (!value) return "—";
  return labels[value] ?? value;
}

export const taskStatusOptions = [
  "TODO",
  "IN_PROGRESS",
  "COMPLETED",
  "OVERDUE",
  "CANCELLED",
];
export const taskPriorityOptions = ["LOW", "MEDIUM", "HIGH", "URGENT"];
export const taskTypeOptions = ["DAILY", "REVIEW", "EXAM", "MILESTONE"];

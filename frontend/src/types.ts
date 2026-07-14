export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  timestamp: string;
}
export interface PageData<T> {
  records: T[];
  page: number;
  size: number;
  total: number;
  pages: number;
}
export interface User {
  id: number;
  username: string;
  nickname: string;
  email: string;
  role: "USER" | "ADMIN";
  status: string;
  studyStage?: string;
  dailyAvailableMinutes: number;
  avatarUrl?: string;
}
export interface Subject {
  id: number;
  name: string;
  category: string;
  targetLevel: number;
  currentLevel: number;
  weaknessLevel: number;
  colorTag: string;
  sortOrder: number;
}
export interface Goal {
  id: number;
  title: string;
  description?: string;
  goalType: string;
  targetDate: string;
  dailyMinutes: number;
  status: string;
  progress: number;
  subjectIds: number[];
}
export interface Task {
  id: number;
  goalId?: number;
  planId?: number;
  stageId?: number;
  subjectId?: number;
  title: string;
  description?: string;
  taskType: string;
  priority: string;
  status: string;
  plannedDate: string;
  deadline?: string;
  estimatedMinutes: number;
  actualMinutes: number;
  accuracyRate?: number;
  completionQuality?: number;
  completedAt?: string;
}
export interface StudyRecord {
  id: number;
  taskId?: number;
  subjectId: number;
  studyDate: string;
  startTime?: string;
  endTime?: string;
  durationMinutes: number;
  accuracyRate?: number;
  concentrationScore?: number;
  difficultyScore?: number;
  note?: string;
}
export interface Recommendation {
  id: number;
  goalId?: number;
  strategyCode: string;
  recommendationType: string;
  title: string;
  content: string;
  reason: string;
  priority: string;
  status: string;
  generatedAt: string;
  expiresAt: string;
}
export interface Notice {
  id: number;
  type: string;
  title: string;
  content: string;
  status: string;
  createdAt: string;
}

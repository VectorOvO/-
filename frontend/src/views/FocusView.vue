<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElNotification } from "element-plus";
import { api } from "../api/http";
import type { Task } from "../types";
import { zhLabel } from "../utils/labels";

interface SavedTimer {
  taskId?: number;
  totalSeconds: number;
  remainingSeconds: number;
  elapsedSeconds: number;
  running: boolean;
  endAt?: number;
}
const storageKey = "smart-study-focus-timer";
const route = useRoute();
const router = useRouter();
const tasks = ref<Task[]>([]);
const selectedTaskId = ref<number>();
const totalSeconds = ref(25 * 60);
const remainingSeconds = ref(25 * 60);
const elapsedSeconds = ref(0);
const running = ref(false);
const isFilling = ref(false);
const completing = ref(false);
const completeDialog = ref(false);
const feedback = ref({
  actualMinutes: 25,
  completionQuality: 4,
  accuracyRate: 80,
  difficultyScore: 3,
  note: "",
});
let timer: number | undefined;
let endAt = 0;

const selectedTask = computed(() =>
  tasks.value.find((item) => item.id === selectedTaskId.value),
);
const progressRatio = computed(() => {
  if (!running.value && elapsedSeconds.value === 0 && !isFilling.value) {
    return 0;
  }
  return remainingSeconds.value / totalSeconds.value;
});
const timeText = computed(
  () =>
    `${String(Math.floor(remainingSeconds.value / 60)).padStart(2, "0")}:${String(remainingSeconds.value % 60).padStart(2, "0")}`,
);
const elapsedMinutes = computed(() =>
  Math.max(1, Math.ceil(elapsedSeconds.value / 60)),
);
const timerStatus = computed(() =>
  running.value
    ? "正在专注"
    : remainingSeconds.value === 0
      ? "本轮完成"
      : elapsedSeconds.value > 0
        ? "已暂停"
        : "准备开始",
);

function persist() {
  const state: SavedTimer = {
    taskId: selectedTaskId.value,
    totalSeconds: totalSeconds.value,
    remainingSeconds: remainingSeconds.value,
    elapsedSeconds: elapsedSeconds.value,
    running: running.value,
    endAt: running.value ? endAt : undefined,
  };
  localStorage.setItem(storageKey, JSON.stringify(state));
}

function restore() {
  const raw = localStorage.getItem(storageKey);
  if (!raw) return;
  try {
    const state = JSON.parse(raw) as SavedTimer;
    selectedTaskId.value = state.taskId;
    totalSeconds.value = state.totalSeconds;
    elapsedSeconds.value = state.elapsedSeconds;
    if (state.running && state.endAt) {
      const left = Math.max(0, Math.ceil((state.endAt - Date.now()) / 1000));
      const consumed = Math.max(0, state.remainingSeconds - left);
      remainingSeconds.value = left;
      elapsedSeconds.value += consumed;
      if (left > 0) {
        running.value = true;
        endAt = state.endAt;
        beginTicking();
      }
    } else remainingSeconds.value = state.remainingSeconds;
  } catch {
    localStorage.removeItem(storageKey);
  }
}

function beginTicking() {
  window.clearInterval(timer);
  timer = window.setInterval(() => {
    const before = remainingSeconds.value;
    remainingSeconds.value = Math.max(
      0,
      Math.ceil((endAt - Date.now()) / 1000),
    );
    elapsedSeconds.value += Math.max(0, before - remainingSeconds.value);
    persist();
    if (remainingSeconds.value === 0) finishCountdown();
  }, 250);
}

async function start() {
  if (remainingSeconds.value <= 0) reset();
  const task = selectedTask.value;
  if (task && ["TODO", "OVERDUE"].includes(task.status)) {
    await api({ url: `/tasks/${task.id}/start`, method: "POST" });
    task.status = "IN_PROGRESS";
  }
  if (!running.value && elapsedSeconds.value === 0) {
    isFilling.value = true;
    setTimeout(() => {
      isFilling.value = false;
      running.value = true;
      endAt = Date.now() + remainingSeconds.value * 1000;
      beginTicking();
      persist();
    }, 800);
  } else {
    running.value = true;
    endAt = Date.now() + remainingSeconds.value * 1000;
    beginTicking();
    persist();
  }
}

function pause() {
  running.value = false;
  window.clearInterval(timer);
  persist();
}

function reset(minutes = Math.round(totalSeconds.value / 60)) {
  pause();
  totalSeconds.value = minutes * 60;
  remainingSeconds.value = totalSeconds.value;
  elapsedSeconds.value = 0;
  persist();
}

function finishCountdown() {
  running.value = false;
  window.clearInterval(timer);
  persist();
  ElNotification({
    title: "本轮专注已完成",
    message: selectedTask.value
      ? "可以填写反馈并完成学习任务。"
      : "休息一下，再开始下一轮学习。",
    type: "success",
    duration: 0,
  });
  if (selectedTask.value) openComplete();
}

function openComplete() {
  if (!selectedTask.value) return;
  feedback.value.actualMinutes = elapsedMinutes.value;
  completeDialog.value = true;
}

async function completeTask() {
  const task = selectedTask.value;
  if (!task) return;
  completing.value = true;
  try {
    await api({
      url: `/tasks/${task.id}/complete`,
      method: "POST",
      data: feedback.value,
    });
    ElMessage.success(
      "任务已完成，学习记录、目标进度、通知和推荐分析已同步更新",
    );
    localStorage.removeItem(storageKey);
    await router.push("/dashboard");
  } finally {
    completing.value = false;
  }
}

function choosePreset(minutes: number) {
  if (running.value) return ElMessage.warning("请先暂停当前倒计时");
  reset(minutes);
}

watch(selectedTaskId, (id) => {
  const task = tasks.value.find((item) => item.id === id);
  if (task && !running.value && elapsedSeconds.value === 0)
    reset(Math.max(1, task.estimatedMinutes));
  persist();
});

onMounted(async () => {
  tasks.value = (await api<Task[]>({ url: "/tasks/today" })).filter(
    (item) => !["COMPLETED", "CANCELLED"].includes(item.status),
  );
  const routeTaskId = Number(route.params.taskId);
  if (routeTaskId && !tasks.value.some((item) => item.id === routeTaskId)) {
    const task = await api<Task>({ url: `/tasks/${routeTaskId}` });
    tasks.value.unshift(task);
  }
  restore();
  if (routeTaskId) selectedTaskId.value = routeTaskId;
});
onBeforeUnmount(() => window.clearInterval(timer));
</script>

<template>
  <div class="focus-page">
    <div class="page-title">
      <div>
        <h1>专注学习</h1>
        <p>选择任务，开启一段不被打扰的倒计时学习</p>
      </div>
      <el-button @click="router.push('/tasks')">返回任务中心</el-button>
    </div>
    <div class="focus-layout">
      <el-card class="focus-card">
        <div class="focus-mode">
          {{ selectedTask ? "任务专注" : "自由专注" }}
        </div>
        <h2>{{ selectedTask?.title || "把注意力留给此刻" }}</h2>
        <p class="focus-subtitle">
          {{
            selectedTask
              ? `${zhLabel(selectedTask.taskType)} · 预计 ${selectedTask.estimatedMinutes} 分钟`
              : "你也可以不关联任务，直接开始一轮专注"
          }}
        </p>
        <div class="custom-progress-ring" :class="{ 'is-filling': isFilling, 'is-ticking': running }">
          <svg width="360" height="360" viewBox="0 0 360 360" style="overflow: visible;">
            <!-- Background ring -->
            <circle cx="180" cy="180" r="150" fill="none" stroke="var(--border-color)" stroke-width="6" />
            <!-- Progress ring -->
            <circle cx="180" cy="180" r="150" fill="none" stroke="var(--color-primary)" stroke-width="12" stroke-linecap="round"
              :stroke-dasharray="2 * Math.PI * 150"
              :stroke-dashoffset="2 * Math.PI * 150 * (1 - progressRatio)"
              transform="rotate(-90 180 180)"
              class="progress-circle" />
          </svg>
          <div class="timer-center">
            <div class="timer-text">{{ timeText }}</div>
            <small>{{ timerStatus }}</small>
          </div>
        </div>
        <div class="timer-actions">
          <el-button
            v-if="isFilling"
            type="primary"
            size="large"
            disabled
            >准备中...</el-button
          >
          <el-button
            v-else-if="!running"
            type="primary"
            size="large"
            @click="start"
            >{{ elapsedSeconds ? "继续专注" : "开始专注" }}</el-button
          >
          <el-button v-else type="warning" size="large" @click="pause"
            >暂停</el-button
          >
          <el-button size="large" @click="reset()">重新计时</el-button>
          <el-button
            v-if="selectedTask && elapsedSeconds"
            type="success"
            size="large"
            @click="openComplete"
            >完成任务</el-button
          >
        </div>
        <div class="preset-row">
          <span>快速时长</span
          ><el-button
            v-for="minutes in [15, 25, 45, 60]"
            :key="minutes"
            round
            :disabled="running"
            @click="choosePreset(minutes)"
            >{{ minutes }} 分钟</el-button
          >
        </div>
      </el-card>
      <div class="focus-side">
        <el-card>
          <template #header><b>关联今日任务</b></template>
          <el-select
            v-model="selectedTaskId"
            clearable
            filterable
            placeholder="选择一个任务（可选）"
            class="full"
            :disabled="running"
          >
            <el-option
              v-for="task in tasks"
              :key="task.id"
              :value="task.id"
              :label="task.title"
              ><span>{{ task.title }}</span
              ><small class="option-meta"
                >{{ task.estimatedMinutes }} 分钟</small
              ></el-option
            >
          </el-select>
          <el-empty
            v-if="!tasks.length"
            description="今日暂无待学习任务"
            :image-size="70"
          />
          <div v-if="selectedTask" class="focus-task-info">
            <div>
              <span>任务状态</span><b>{{ zhLabel(selectedTask.status) }}</b>
            </div>
            <div>
              <span>优先级</span><b>{{ zhLabel(selectedTask.priority) }}</b>
            </div>
            <div>
              <span>计划日期</span><b>{{ selectedTask.plannedDate }}</b>
            </div>
          </div>
        </el-card>
        <el-card class="focus-tip"
          ><template #header><b>专注小提示</b></template>
          <p>
            开始前关闭无关通知，把较大的任务拆成 25—45
            分钟的小段。每轮结束后短暂起身活动，再决定是否继续。
          </p></el-card
        >
      </div>
    </div>
    <el-dialog v-model="completeDialog" title="完成任务反馈" width="540px">
      <el-alert
        title="提交后会生成学习记录，并触发目标进度更新、站内通知和推荐策略分析。"
        type="success"
        :closable="false"
      />
      <el-form label-position="top" class="feedback-form">
        <div class="form-row">
          <el-form-item label="实际学习时长（分钟）"
            ><el-input-number
              v-model="feedback.actualMinutes"
              :min="1"
              :max="720" /></el-form-item
          ><el-form-item label="正确率（%）"
            ><el-input-number
              v-model="feedback.accuracyRate"
              :min="0"
              :max="100"
          /></el-form-item>
        </div>
        <el-form-item label="完成质量"
          ><el-rate v-model="feedback.completionQuality"
        /></el-form-item>
        <el-form-item label="任务难度"
          ><el-rate v-model="feedback.difficultyScore"
        /></el-form-item>
        <el-form-item label="学习备注"
          ><el-input v-model="feedback.note" type="textarea" :rows="3"
        /></el-form-item>
      </el-form>
      <template #footer
        ><el-button @click="completeDialog = false">继续学习</el-button
        ><el-button type="success" :loading="completing" @click="completeTask"
          >确认完成任务</el-button
        ></template
      >
    </el-dialog>
  </div>
</template>

<style scoped>
.custom-progress-ring {
  position: relative;
  width: 360px;
  height: 360px;
  margin: 0 auto 32px;
}
.progress-circle {
  transition: stroke-dashoffset 0.25s linear;
  filter: drop-shadow(0 0 8px rgba(var(--color-primary-rgb), 0.5));
}
.custom-progress-ring.is-filling .progress-circle {
  transition: stroke-dashoffset 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}
.custom-progress-ring.is-ticking .progress-circle {
  animation: pulse-glow 3s infinite ease-in-out;
}
@keyframes pulse-glow {
  0%, 100% {
    filter: drop-shadow(0 0 6px rgba(var(--color-primary-rgb), 0.3));
  }
  50% {
    filter: drop-shadow(0 0 18px rgba(var(--color-primary-rgb), 0.8));
  }
}
.timer-center {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
</style>

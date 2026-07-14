<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api/http";
import { ElMessage } from "element-plus";
import type { Goal, Subject } from "../types";
import { zhLabel } from "../utils/labels";
const router = useRouter(),
  goals = ref<Goal[]>([]),
  subjects = ref<Subject[]>([]),
  dialog = ref(false),
  editing = ref<number>();
const form = reactive({
  title: "",
  description: "",
  goalType: "GENERAL",
  targetDate: "",
  dailyMinutes: 120,
  subjectIds: [] as number[],
});
const goalTypes = ["POSTGRADUATE_EXAM", "CET", "COURSE_EXAM", "GENERAL"];
async function load() {
  [goals.value, subjects.value] = await Promise.all([
    api({ url: "/goals" }),
    api({ url: "/subjects" }),
  ]);
}
function open(goal?: Goal) {
  editing.value = goal?.id;
  Object.assign(
    form,
    goal
      ? { ...goal, subjectIds: goal.subjectIds }
      : {
          title: "",
          description: "",
          goalType: "GENERAL",
          targetDate: "",
          dailyMinutes: 120,
          subjectIds: [],
        },
  );
  dialog.value = true;
}
async function save() {
  const data = {
    ...form,
    subjects: form.subjectIds.map((subjectId) => ({ subjectId, weight: 1 })),
  };
  await api({
    url: editing.value ? `/goals/${editing.value}` : "/goals",
    method: editing.value ? "PUT" : "POST",
    data,
  });
  ElMessage.success("目标已保存");
  dialog.value = false;
  load();
}
async function action(id: number, name: string) {
  await api({ url: `/goals/${id}/${name}`, method: "POST" });
  load();
}
async function generate(goal: Goal) {
  const data = await api<{ planId: number; summary: string }>({
    url: "/plans/generate",
    method: "POST",
    data: {
      goalId: goal.id,
      targetDate: goal.targetDate,
      dailyMinutes: goal.dailyMinutes,
    },
  });
  ElMessage.success(data.summary);
  router.push(`/plans/${data.planId}`);
}
onMounted(load);
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>目标与计划</h1>
        <p>目标、学科与自动生成的学习计划统一管理</p>
      </div>
      <div>
        <el-button @click="router.push('/subjects')">管理学科</el-button
        ><el-button @click="router.push('/plans')">查看学习计划</el-button
        ><el-button type="primary" @click="open()">新建目标</el-button>
      </div>
    </div>
    <div class="goal-grid">
      <el-card v-for="goal in goals" :key="goal.id" class="goal-card"
        ><div class="card-head">
          <el-tag>{{ zhLabel(goal.goalType) }}</el-tag
          ><el-tag :type="goal.status === 'ACTIVE' ? 'success' : 'info'">{{
            zhLabel(goal.status)
          }}</el-tag>
        </div>
        <h3>{{ goal.title }}</h3>
        <p>{{ goal.description || "暂无描述" }}</p>
        <el-progress :percentage="Number(goal.progress)" :stroke-width="10" />
        <div class="goal-meta">
          <span>每天 {{ goal.dailyMinutes }} 分钟</span
          ><span>截止 {{ goal.targetDate }}</span>
        </div>
        <div class="actions">
          <el-button link @click="open(goal)">编辑</el-button
          ><el-button
            v-if="goal.status === 'DRAFT'"
            link
            type="success"
            @click="action(goal.id, 'activate')"
            >激活</el-button
          ><el-button
            v-if="goal.status === 'ACTIVE'"
            link
            type="warning"
            @click="action(goal.id, 'pause')"
            >暂停</el-button
          ><el-button
            v-if="goal.status === 'PAUSED'"
            link
            type="success"
            @click="action(goal.id, 'resume')"
            >恢复</el-button
          ><el-button
            v-if="goal.status === 'ACTIVE'"
            link
            type="primary"
            @click="generate(goal)"
            >生成计划</el-button
          ><el-dropdown
            ><el-button link>更多</el-button
            ><template #dropdown
              ><el-dropdown-menu
                ><el-dropdown-item @click="action(goal.id, 'complete')"
                  >标记完成</el-dropdown-item
                ><el-dropdown-item @click="action(goal.id, 'cancel')"
                  >取消目标</el-dropdown-item
                ></el-dropdown-menu
              ></template
            ></el-dropdown
          >
        </div></el-card
      ><el-empty
        v-if="!goals.length"
        description="创建目标后即可生成智能学习计划"
      />
    </div>
    <el-dialog
      v-model="dialog"
      :title="editing ? '编辑目标' : '新建学习目标'"
      width="620px"
      ><el-form label-position="top"
        ><el-form-item label="目标名称"
          ><el-input v-model="form.title" /></el-form-item
        ><el-form-item label="目标类型"
          ><el-select v-model="form.goalType" class="full"
            ><el-option
              v-for="item in goalTypes"
              :key="item"
              :label="zhLabel(item)"
              :value="item" /></el-select></el-form-item
        ><el-form-item label="目标日期"
          ><el-date-picker
            v-model="form.targetDate"
            value-format="YYYY-MM-DD"
            class="full" /></el-form-item
        ><el-form-item label="每日学习分钟"
          ><el-input-number
            v-model="form.dailyMinutes"
            :min="10"
            :max="1440" /></el-form-item
        ><el-form-item label="关联学科"
          ><el-select v-model="form.subjectIds" multiple class="full"
            ><el-option
              v-for="subject in subjects"
              :key="subject.id"
              :label="subject.name"
              :value="subject.id" /></el-select></el-form-item
        ><el-form-item label="描述"
          ><el-input
            v-model="form.description"
            type="textarea"
            :rows="3" /></el-form-item></el-form
      ><template #footer
        ><el-button @click="dialog = false">取消</el-button
        ><el-button type="primary" @click="save">保存目标</el-button></template
      ></el-dialog
    >
  </div>
</template>

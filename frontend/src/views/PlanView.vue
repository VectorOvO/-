<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { api } from "../api/http";
import type { Task } from "../types";
import { zhLabel } from "../utils/labels";
interface Stage {
  id: number;
  name: string;
  description: string;
  stageOrder: number;
  startDate: string;
  endDate: string;
}
interface Plan {
  id: number;
  name: string;
  status: string;
  startDate: string;
  endDate: string;
  dailyMinutes: number;
  totalDays: number;
  taskCount: number;
  stages: Stage[];
}
const route = useRoute(),
  router = useRouter(),
  plans = ref<Plan[]>([]),
  selected = ref<Plan>(),
  tasks = ref<Task[]>([]);
async function select(plan: Plan) {
  selected.value = await api({ url: `/plans/${plan.id}` });
  tasks.value = await api({ url: `/plans/${plan.id}/tasks` });
  if (String(route.params.id) !== String(plan.id))
    router.replace(`/plans/${plan.id}`);
}
onMounted(async () => {
  plans.value = await api({ url: "/plans" });
  const id = Number(route.params.id);
  const plan = plans.value.find((item) => item.id === id) || plans.value[0];
  if (plan) select(plan);
});
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>学习计划</h1>
        <p>计划生成流程固定，阶段结构会根据目标类型动态变化</p>
      </div>
      <el-button @click="router.push('/goals')">返回目标管理</el-button>
    </div>
    <el-empty
      v-if="!plans.length"
      description="尚未生成计划，请先在目标页面生成"
    />
    <div v-else class="plan-layout">
      <el-card class="plan-list"
        ><div
          v-for="plan in plans"
          :key="plan.id"
          class="plan-item"
          :class="{ active: selected?.id === plan.id }"
          @click="select(plan)"
        >
          <b>{{ plan.name }}</b
          ><small>{{ plan.startDate }} 至 {{ plan.endDate }}</small
          ><el-tag size="small">{{ plan.taskCount }} 个任务</el-tag>
        </div></el-card
      >
      <div v-if="selected">
        <el-card class="plan-hero"
          ><div>
            <el-tag type="success">{{ zhLabel(selected.status) }}</el-tag>
            <h2>{{ selected.name }}</h2>
            <p>
              每天 {{ selected.dailyMinutes }} 分钟 · 共
              {{ selected.totalDays }} 天 · 自动生成
              {{ selected.taskCount }} 个基础任务
            </p>
          </div></el-card
        ><el-timeline class="stage-line"
          ><el-timeline-item
            v-for="stage in selected.stages"
            :key="stage.id"
            :timestamp="`${stage.startDate} — ${stage.endDate}`"
            placement="top"
            ><el-card
              ><h3>{{ stage.stageOrder }}. {{ stage.name }}</h3>
              <p>{{ stage.description }}</p></el-card
            ></el-timeline-item
          ></el-timeline
        ><el-card
          ><template #header><b>计划任务</b></template
          ><el-table :data="tasks" max-height="420"
            ><el-table-column
              prop="plannedDate"
              label="日期"
              width="120"
            /><el-table-column prop="title" label="任务" /><el-table-column
              label="类型"
              width="110"
              ><template #default="{ row }">{{
                zhLabel(row.taskType)
              }}</template></el-table-column
            ><el-table-column
              prop="estimatedMinutes"
              label="分钟"
              width="90"
            /><el-table-column label="状态" width="110"
              ><template #default="{ row }">{{
                zhLabel(row.status)
              }}</template></el-table-column
            ></el-table
          ></el-card
        >
      </div>
    </div>
  </div>
</template>

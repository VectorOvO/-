<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api/http";
import ChartBox from "../components/ChartBox.vue";
import type { Goal, Recommendation, Task } from "../types";
import { zhLabel } from "../utils/labels";
interface Dashboard {
  todayStudyMinutes: number;
  todayCompletedTasks: number;
  studyStreakDays: number;
  weeklyCompletionRate: number;
  weeklyStudyMinutes: number;
  activeGoalCount: number;
  unreadRecommendationCount: number;
  overdueTaskCount: number;
}
interface Point {
  label: string;
  value: number;
}
const router = useRouter(),
  loading = ref(true),
  stats = ref<Dashboard>(),
  trend = ref<Point[]>([]),
  distribution = ref<Point[]>([]),
  today = ref<Task[]>([]),
  goals = ref<Goal[]>([]),
  recommendations = ref<Recommendation[]>([]);
const trendOption = computed(() => ({
  tooltip: { trigger: "axis" },
  grid: { left: 45, right: 20, top: 30, bottom: 35 },
  xAxis: {
    type: "category",
    data: trend.value.map((x) => x.label.slice(5)),
    axisLine: { lineStyle: { color: "#dbe3ef" } },
  },
  yAxis: {
    type: "value",
    name: "分钟",
    splitLine: { lineStyle: { color: "#eef2f7" } },
  },
  series: [
    {
      type: "line",
      smooth: true,
      data: trend.value.map((x) => x.value),
      areaStyle: { color: "rgba(73,126,255,.12)" },
      lineStyle: { width: 3, color: "#497eff" },
      itemStyle: { color: "#497eff" },
    },
  ],
}));
const pieOption = computed(() => ({
  tooltip: { trigger: "item" },
  legend: { bottom: 0 },
  series: [
    {
      type: "pie",
      radius: ["44%", "70%"],
      center: ["50%", "43%"],
      data: distribution.value.map((x) => ({ name: x.label, value: x.value })),
      label: { formatter: "{b}\n{d}%" },
    },
  ],
}));
onMounted(async () => {
  try {
    [
      stats.value,
      trend.value,
      distribution.value,
      today.value,
      goals.value,
      recommendations.value,
    ] = await Promise.all([
      api({ url: "/analytics/dashboard" }),
      api({ url: "/analytics/study-trend?days=7" }),
      api({ url: "/analytics/subject-distribution" }),
      api({ url: "/tasks/today" }),
      api({ url: "/goals" }),
      api({ url: "/recommendations" }),
    ]);
  } finally {
    loading.value = false;
  }
});
</script>
<template>
  <div v-loading="loading">
    <div class="page-title">
      <div>
        <h1>学习工作台</h1>
        <p>今天要做什么、学习效果如何，都在一个页面掌握</p>
      </div>
      <el-button type="primary" size="large" @click="router.push('/focus')"
        >进入专注倒计时</el-button
      >
    </div>
    <div class="quick-nav">
      <button @click="router.push('/goals')">
        <b>目标与计划</b><span>创建目标、学科和自动计划</span></button
      ><button @click="router.push('/tasks')">
        <b>任务中心</b><span>查看、筛选和创建学习任务</span></button
      ><button @click="router.push('/records')">
        <b>学习记录</b><span>补录和查看真实学习明细</span></button
      ><button @click="router.push('/recommendations')">
        <b>消息与建议</b><span>查看可解释的个性化提醒</span>
      </button>
    </div>
    <div class="stat-grid">
      <div class="stat-card blue">
        <span>今日学习时长</span
        ><b>{{ stats?.todayStudyMinutes || 0 }}<small> 分钟</small></b
        ><em>本周 {{ stats?.weeklyStudyMinutes || 0 }} 分钟</em>
      </div>
      <div class="stat-card green">
        <span>今日完成任务</span
        ><b>{{ stats?.todayCompletedTasks || 0 }}<small> 项</small></b
        ><em>保持稳定完成节奏</em>
      </div>
      <div class="stat-card amber">
        <span>本周完成率</span
        ><b>{{ stats?.weeklyCompletionRate || 0 }}<small> %</small></b
        ><em>延期 {{ stats?.overdueTaskCount || 0 }} 项</em>
      </div>
      <div class="stat-card purple">
        <span>连续学习</span
        ><b>{{ stats?.studyStreakDays || 0 }}<small> 天</small></b
        ><em>活跃目标 {{ stats?.activeGoalCount || 0 }} 个</em>
      </div>
    </div>
    <div class="two-col">
      <el-card
        ><template #header
          ><div class="card-head">
            <b>最近七天学习趋势</b><span>单位：分钟</span>
          </div></template
        ><ChartBox :option="trendOption" :empty="!trend.length" /></el-card
      ><el-card
        ><template #header
          ><div class="card-head">
            <b>近三十天学科时间占比</b><span>学习行为分布</span>
          </div></template
        ><ChartBox :option="pieOption" :empty="!distribution.length"
      /></el-card>
    </div>
    <div class="dashboard-bottom">
      <el-card
        ><template #header
          ><div class="card-head">
            <b>今日任务</b
            ><el-link @click="router.push('/tasks')">查看全部</el-link>
          </div></template
        ><el-empty v-if="!today.length" description="今天没有安排任务" />
        <div
          v-for="task in today.slice(0, 5)"
          :key="task.id"
          class="mini-row task-entry"
        >
          <el-tag
            :type="
              task.priority === 'URGENT'
                ? 'danger'
                : task.priority === 'HIGH'
                  ? 'warning'
                  : 'info'
            "
            >{{ zhLabel(task.priority) }}</el-tag
          ><span>{{ task.title }}</span
          ><el-button
            v-if="!['COMPLETED', 'CANCELLED'].includes(task.status)"
            link
            type="primary"
            @click="router.push(`/focus/${task.id}`)"
            >开始专注</el-button
          ><small v-else>{{ zhLabel(task.status) }}</small>
        </div></el-card
      ><el-card
        ><template #header
          ><div class="card-head">
            <b>活跃目标</b
            ><el-link @click="router.push('/goals')">管理目标</el-link>
          </div></template
        ><el-empty
          v-if="!goals.filter((x) => x.status === 'ACTIVE').length"
          description="暂无活跃目标" />
        <div
          v-for="goal in goals.filter((x) => x.status === 'ACTIVE').slice(0, 4)"
          :key="goal.id"
          class="goal-mini"
        >
          <div>
            <b>{{ goal.title }}</b
            ><small>截止 {{ goal.targetDate }}</small>
          </div>
          <el-progress :percentage="Number(goal.progress)" /></div></el-card
      ><el-card
        ><template #header
          ><div class="card-head">
            <b>最新智能建议</b
            ><el-badge
              :value="stats?.unreadRecommendationCount || 0"
            /></div></template
        ><el-empty v-if="!recommendations.length" description="暂无建议" />
        <div
          v-for="recommendation in recommendations.slice(0, 3)"
          :key="recommendation.id"
          class="rec-mini"
        >
          <el-tag size="small">{{
            zhLabel(recommendation.strategyCode)
          }}</el-tag
          ><b>{{ recommendation.title }}</b>
          <p>{{ recommendation.reason }}</p>
        </div></el-card
      >
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { api } from "../api/http";
import ChartBox from "../components/ChartBox.vue";
interface Point {
  label: string;
  value: number;
}
interface TaskStats {
  statusDistribution: Point[];
  weeklyCompletion: { week: string; value: number }[];
}
interface Rank {
  id: number;
  name: string;
  weaknessLevel: number;
  minutes: number;
  accuracy?: number;
}
const trend = ref<Point[]>([]),
  subjects = ref<Point[]>([]),
  tasks = ref<TaskStats>({ statusDistribution: [], weeklyCompletion: [] }),
  ranking = ref<Rank[]>([]);
const line = computed(() => ({
  tooltip: { trigger: "axis" },
  xAxis: { type: "category", data: trend.value.map((x) => x.label.slice(5)) },
  yAxis: { type: "value" },
  series: [
    {
      type: "line",
      smooth: true,
      data: trend.value.map((x) => x.value),
      areaStyle: {},
      lineStyle: { color: "#497eff" },
    },
  ],
}));
const pie = computed(() => ({
  tooltip: { trigger: "item" },
  legend: { bottom: 0 },
  series: [
    {
      type: "pie",
      radius: ["40%", "68%"],
      data: subjects.value.map((x) => ({ name: x.label, value: x.value })),
    },
  ],
}));
const bar = computed(() => ({
  tooltip: { trigger: "axis" },
  xAxis: {
    type: "category",
    data: tasks.value.weeklyCompletion.map((x) => String(x.week)),
  },
  yAxis: { type: "value", max: 100 },
  series: [
    {
      type: "bar",
      data: tasks.value.weeklyCompletion.map((x) => x.value),
      itemStyle: { color: "#37b58b", borderRadius: [6, 6, 0, 0] },
    },
  ],
}));
const status = computed(() => ({
  tooltip: { trigger: "item" },
  series: [
    {
      type: "pie",
      radius: "68%",
      data: tasks.value.statusDistribution.map((x) => ({
        name: x.label,
        value: x.value,
      })),
    },
  ],
}));
onMounted(async () => {
  [trend.value, subjects.value, tasks.value, ranking.value] = await Promise.all(
    [
      api({ url: "/analytics/study-trend?days=30" }),
      api({ url: "/analytics/subject-distribution" }),
      api({ url: "/analytics/task-statistics" }),
      api({ url: "/analytics/subject-ranking" }),
    ],
  );
});
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>数据分析</h1>
        <p>所有图表由后端数据库聚合查询生成</p>
      </div>
    </div>
    <div class="two-col">
      <el-card
        ><template #header><b>近30天学习时长</b></template
        ><ChartBox :option="line" :empty="!trend.length" /></el-card
      ><el-card
        ><template #header><b>学科时长占比</b></template
        ><ChartBox :option="pie" :empty="!subjects.length" /></el-card
      ><el-card
        ><template #header><b>每周任务完成率</b></template
        ><ChartBox
          :option="bar"
          :empty="!tasks.weeklyCompletion.length" /></el-card
      ><el-card
        ><template #header><b>任务状态分布</b></template
        ><ChartBox :option="status" :empty="!tasks.statusDistribution.length"
      /></el-card>
    </div>
    <el-card class="mt"
      ><template #header><b>学科学习情况排行</b></template
      ><el-table :data="ranking"
        ><el-table-column
          type="index"
          label="排名"
          width="80" /><el-table-column
          prop="name"
          label="学科" /><el-table-column
          prop="minutes"
          label="近30天分钟" /><el-table-column
          prop="accuracy"
          label="平均正确率"
          ><template #default="{ row }"
            >{{ row.accuracy ?? "—" }}%</template
          ></el-table-column
        ><el-table-column prop="weaknessLevel" label="薄弱度"
          ><template #default="{ row }"
            ><el-rate
              :model-value="row.weaknessLevel"
              disabled /></template></el-table-column></el-table
    ></el-card>
  </div>
</template>

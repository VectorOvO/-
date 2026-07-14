<script setup lang="ts">
import * as echarts from "echarts";
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
const props = defineProps<{
  option: object;
  height?: string;
  empty?: boolean;
}>();
const el = ref<HTMLDivElement>(),
  chart = ref<echarts.ECharts>();
function render() {
  nextTick(() => {
    if (!el.value) return;
    chart.value ??= echarts.init(el.value);
    chart.value.setOption(props.option as echarts.EChartsOption, true);
  });
}
function resize() {
  chart.value?.resize();
}
watch(() => props.option, render, { deep: true });
onMounted(() => {
  render();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  chart.value?.dispose();
});
</script>
<template>
  <div v-if="empty" class="chart-empty">
    <el-empty description="暂无数据，完成一次学习后即可生成图表" />
  </div>
  <div v-else ref="el" :style="{ height: height || '320px', width: '100%' }" />
</template>

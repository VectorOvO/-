<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api/http";
import { ElMessage } from "element-plus";
import type { Recommendation } from "../types";
import { zhLabel } from "../utils/labels";
const router = useRouter(),
  list = ref<Recommendation[]>([]),
  generating = ref(false);
async function load() {
  list.value = await api({ url: "/recommendations" });
}
async function generate() {
  generating.value = true;
  try {
    const result = await api<{ generatedCount: number }>({
      url: "/recommendations/generate",
      method: "POST",
    });
    ElMessage.success(`本次生成 ${result.generatedCount} 条新建议`);
    load();
  } finally {
    generating.value = false;
  }
}
async function action(id: number, name: string) {
  await api({ url: `/recommendations/${id}/${name}`, method: "POST" });
  load();
}
onMounted(load);
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>消息与智能建议</h1>
        <p>基于可解释规则分析学习行为，不调用外部大模型</p>
      </div>
      <div>
        <el-button @click="router.push('/notifications')"
          >查看站内通知</el-button
        ><el-button type="primary" :loading="generating" @click="generate"
          >分析最新行为</el-button
        >
      </div>
    </div>
    <el-alert
      title="分析依据包括最近七天完成率、学科时间占比、延期压力、目标截止日期、疲劳时长和正确率，每条建议都会说明触发原因。"
      type="info"
      show-icon
      :closable="false"
      class="mb"
    />
    <div class="recommendation-list">
      <el-card
        v-for="item in list"
        :key="item.id"
        class="recommendation-card"
        :class="item.priority.toLowerCase()"
        ><div class="rec-top">
          <div>
            <el-tag>{{ zhLabel(item.strategyCode) }}</el-tag
            ><el-tag :type="item.status === 'UNREAD' ? 'danger' : 'info'">{{
              zhLabel(item.status)
            }}</el-tag>
          </div>
          <small>{{ item.generatedAt.replace("T", " ").slice(0, 16) }}</small>
        </div>
        <h3>{{ item.title }}</h3>
        <p class="rec-content">{{ item.content }}</p>
        <div class="reason"><b>推荐原因：</b>{{ item.reason }}</div>
        <div class="actions">
          <el-button
            v-if="item.status === 'UNREAD'"
            @click="action(item.id, 'read')"
            >标记已读</el-button
          ><el-button type="primary" @click="action(item.id, 'accept')"
            >接受建议</el-button
          ><el-button @click="action(item.id, 'ignore')">忽略</el-button>
        </div></el-card
      ><el-empty
        v-if="!list.length"
        description="点击“分析最新行为”生成个性化建议"
      />
    </div>
  </div>
</template>

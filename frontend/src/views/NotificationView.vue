<script setup lang="ts">
import { onMounted, ref } from "vue";
import { api } from "../api/http";
import type { Notice } from "../types";
import { zhLabel } from "../utils/labels";
const list = ref<Notice[]>([]);
async function load() {
  list.value = await api({ url: "/notifications" });
}
async function read(id: number) {
  await api({ url: `/notifications/${id}/read`, method: "POST" });
  load();
}
async function all() {
  await api({ url: "/notifications/read-all", method: "POST" });
  load();
}
onMounted(load);
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>通知中心</h1>
        <p>计划、任务和智能建议的站内消息</p>
      </div>
      <el-button @click="all">全部标为已读</el-button>
    </div>
    <el-card
      ><div
        v-for="notice in list"
        :key="notice.id"
        class="notice-row"
        :class="{ unread: notice.status === 'UNREAD' }"
        @click="notice.status === 'UNREAD' && read(notice.id)"
      >
        <div class="notice-dot"></div>
        <div>
          <b>{{ notice.title }}</b>
          <p>{{ notice.content }}</p>
        </div>
        <div>
          <el-tag size="small">{{ zhLabel(notice.type) }}</el-tag
          ><small>{{ notice.createdAt.replace("T", " ").slice(0, 16) }}</small>
        </div>
      </div>
      <el-empty v-if="!list.length" description="暂无通知"
    /></el-card>
  </div>
</template>

<script setup lang="ts">
defineProps<{ code: string; title: string }>();
</script>
<template>
  <div class="status-page">
    <div class="status-code">{{ code }}</div>
    <h1>{{ title }}</h1>
    <p>当前地址无法继续访问，请返回系统首页。</p>
    <el-button type="primary" @click="$router.push('/dashboard')"
      >返回首页</el-button
    >
  </div>
</template>

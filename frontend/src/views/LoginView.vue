<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
const auth = useAuthStore(),
  router = useRouter(),
  loading = ref(false),
  form = reactive({ username: "demo", password: "Demo@123456" });
async function submit() {
  loading.value = true;
  try {
    await auth.login(form.username, form.password);
    router.push(auth.isAdmin ? "/admin" : "/dashboard");
  } finally {
    loading.value = false;
  }
}
</script>
<template>
  <div class="auth-page">
    <section class="auth-hero">
      <div class="hero-tag">基于学习行为分析</div>
      <h1>让每一分钟学习<br /><span>都有清晰方向</span></h1>
      <p>目标管理、动态计划、学习反馈、可解释推荐，构成完整学习闭环。</p>
      <div class="hero-grid">
        <div><b>规则透明</b><small>推荐原因可解释</small></div>
        <div><b>计划可执行</b><small>按薄弱度分配时间</small></div>
        <div><b>数据真实</b><small>由学习记录聚合</small></div>
      </div>
    </section>
    <el-card class="auth-card"
      ><template #header
        ><div>
          <h2>欢迎回来</h2>
          <p>登录智能学习规划系统</p>
        </div></template
      ><el-form :model="form" label-position="top" @keyup.enter="submit"
        ><el-form-item label="用户名"
          ><el-input v-model="form.username" size="large" /></el-form-item
        ><el-form-item label="密码"
          ><el-input
            v-model="form.password"
            type="password"
            show-password
            size="large" /></el-form-item
        ><el-button
          type="primary"
          size="large"
          :loading="loading"
          class="full"
          @click="submit"
          >登录系统</el-button
        ></el-form
      >
      <div class="auth-foot">
        还没有账号？<router-link to="/register">立即注册</router-link>
        <div class="demo-tip">演示账号：demo / Demo@123456</div>
      </div></el-card
    >
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api/http";
import { ElMessage } from "element-plus";
const router = useRouter(),
  loading = ref(false),
  form = reactive({
    username: "",
    nickname: "",
    email: "",
    password: "",
    confirmPassword: "",
  });
async function submit() {
  if (form.password !== form.confirmPassword) {
    ElMessage.warning("两次密码不一致");
    return;
  }
  loading.value = true;
  try {
    await api({ url: "/auth/register", method: "POST", data: form });
    ElMessage.success("注册成功，请登录");
    router.push("/login");
  } finally {
    loading.value = false;
  }
}
</script>
<template>
  <div class="auth-page">
    <section class="auth-hero">
      <div class="hero-tag">建立你的学习画像</div>
      <h1>从一个目标开始<br /><span>形成持续反馈</span></h1>
      <p>系统根据任务完成率、学习时长、正确率和延期情况提供个性化建议。</p>
    </section>
    <el-card class="auth-card"
      ><template #header><h2>创建学习账号</h2></template
      ><el-form label-position="top"
        ><el-form-item label="用户名"
          ><el-input
            v-model="form.username"
            placeholder="字母开头，4-20位" /></el-form-item
        ><el-form-item label="昵称"
          ><el-input v-model="form.nickname" /></el-form-item
        ><el-form-item label="邮箱"
          ><el-input v-model="form.email" /></el-form-item
        ><el-form-item label="密码"
          ><el-input
            v-model="form.password"
            type="password"
            show-password /></el-form-item
        ><el-form-item label="确认密码"
          ><el-input
            v-model="form.confirmPassword"
            type="password"
            show-password /></el-form-item
        ><el-button
          class="full"
          type="primary"
          :loading="loading"
          @click="submit"
          >注册</el-button
        ></el-form
      >
      <div class="auth-foot">
        已有账号？<router-link to="/login">返回登录</router-link>
      </div></el-card
    >
  </div>
</template>

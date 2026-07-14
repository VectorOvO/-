<script setup lang="ts">
import { reactive, ref, onMounted } from "vue";
import { api } from "../api/http";
import { useAuthStore } from "../stores/auth";
import { ElMessage } from "element-plus";
const auth = useAuthStore(),
  saving = ref(false),
  profile = reactive({
    nickname: "",
    email: "",
    studyStage: "",
    dailyAvailableMinutes: 120,
    avatarUrl: "",
  }),
  password = reactive({
    oldPassword: "",
    newPassword: "",
    confirmPassword: "",
  });
onMounted(() => Object.assign(profile, auth.user));
async function save() {
  saving.value = true;
  try {
    await api({ url: "/auth/profile", method: "PUT", data: profile });
    await auth.loadMe();
    ElMessage.success("个人资料已更新");
  } finally {
    saving.value = false;
  }
}
async function changePassword() {
  await api({ url: "/auth/password", method: "PUT", data: password });
  ElMessage.success("密码修改成功");
  Object.assign(password, {
    oldPassword: "",
    newPassword: "",
    confirmPassword: "",
  });
}
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>个人中心</h1>
        <p>维护学习阶段和每日可用时间</p>
      </div>
    </div>
    <div class="profile-grid">
      <el-card
        ><template #header><b>基本资料</b></template
        ><el-form label-position="top"
          ><el-form-item label="用户名"
            ><el-input
              :model-value="auth.user?.username"
              disabled /></el-form-item
          ><el-form-item label="昵称"
            ><el-input v-model="profile.nickname" /></el-form-item
          ><el-form-item label="邮箱"
            ><el-input v-model="profile.email" /></el-form-item
          ><el-form-item label="学习阶段"
            ><el-input v-model="profile.studyStage" /></el-form-item
          ><el-form-item label="每日可用分钟"
            ><el-input-number
              v-model="profile.dailyAvailableMinutes"
              :min="10"
              :max="1440" /></el-form-item
          ><el-button type="primary" :loading="saving" @click="save"
            >保存资料</el-button
          ></el-form
        ></el-card
      ><el-card
        ><template #header><b>修改密码</b></template
        ><el-form label-position="top"
          ><el-form-item label="原密码"
            ><el-input
              v-model="password.oldPassword"
              type="password"
              show-password /></el-form-item
          ><el-form-item label="新密码"
            ><el-input
              v-model="password.newPassword"
              type="password"
              show-password /></el-form-item
          ><el-form-item label="确认新密码"
            ><el-input
              v-model="password.confirmPassword"
              type="password"
              show-password /></el-form-item
          ><el-button @click="changePassword">修改密码</el-button></el-form
        ><el-alert
          class="mt"
          title="密码使用 BCrypt 单向散列保存；修改后已有 JWT 在到期前仍可使用。"
          type="info"
          :closable="false"
      /></el-card>
    </div>
  </div>
</template>

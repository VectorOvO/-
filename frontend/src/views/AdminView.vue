<script setup lang="ts">
import { onMounted, ref } from "vue";
import { api } from "../api/http";
import { ElMessage } from "element-plus";
import type { PageData, User } from "../types";
import { zhLabel } from "../utils/labels";
interface Stats {
  userCount: number;
  activeUserCount7Days: number;
  goalCount: number;
  taskCount: number;
  completedTaskCount: number;
  status: string;
}
interface Config {
  id: number;
  configKey: string;
  configValue: string;
  valueType: string;
  description: string;
  enabled: boolean;
}
const stats = ref<Stats>(),
  users = ref<User[]>([]),
  configs = ref<Config[]>([]),
  keyword = ref("");
async function load() {
  const [statData, userData, configData] = await Promise.all([
    api<Stats>({ url: "/admin/dashboard" }),
    api<PageData<User>>({
      url: "/admin/users",
      params: { keyword: keyword.value },
    }),
    api<Config[]>({ url: "/admin/configs" }),
  ]);
  stats.value = statData;
  users.value = userData.records;
  configs.value = configData;
}
async function changeStatus(user: User) {
  await api({
    url: `/admin/users/${user.id}/${user.status === "ENABLED" ? "disable" : "enable"}`,
    method: "POST",
  });
  ElMessage.success("用户状态已更新");
  load();
}
async function save(config: Config) {
  await api({
    url: `/admin/configs/${config.id}`,
    method: "PUT",
    data: { configValue: config.configValue },
  });
  ElMessage.success("配置已更新并刷新缓存");
}
onMounted(load);
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>管理控制台</h1>
        <p>用户、运行统计与智能建议阈值管理</p>
      </div>
      <el-tag type="success" size="large">{{
        stats ? zhLabel(stats.status) : "加载中"
      }}</el-tag>
    </div>
    <div class="stat-grid admin-stats">
      <div class="stat-card blue">
        <span>用户总数</span><b>{{ stats?.userCount || 0 }}</b>
      </div>
      <div class="stat-card green">
        <span>七日活跃用户</span><b>{{ stats?.activeUserCount7Days || 0 }}</b>
      </div>
      <div class="stat-card amber">
        <span>目标总数</span><b>{{ stats?.goalCount || 0 }}</b>
      </div>
      <div class="stat-card purple">
        <span>任务总数</span><b>{{ stats?.taskCount || 0 }}</b>
      </div>
    </div>
    <el-tabs
      ><el-tab-pane label="用户管理"
        ><el-card
          ><div class="filters">
            <el-input
              v-model="keyword"
              placeholder="搜索用户名、昵称或邮箱"
              clearable
              @keyup.enter="load"
            /><el-button @click="load">搜索</el-button>
          </div>
          <el-table :data="users"
            ><el-table-column prop="username" label="用户名" /><el-table-column
              prop="nickname"
              label="昵称"
            /><el-table-column prop="email" label="邮箱" /><el-table-column
              label="角色"
              ><template #default="{ row }">{{
                zhLabel(row.role)
              }}</template></el-table-column
            ><el-table-column label="状态"
              ><template #default="{ row }"
                ><el-tag
                  :type="row.status === 'ENABLED' ? 'success' : 'danger'"
                  >{{ zhLabel(row.status) }}</el-tag
                ></template
              ></el-table-column
            ><el-table-column label="操作"
              ><template #default="{ row }"
                ><el-button
                  v-if="row.role !== 'ADMIN'"
                  link
                  :type="row.status === 'ENABLED' ? 'danger' : 'success'"
                  @click="changeStatus(row)"
                  >{{ row.status === "ENABLED" ? "禁用" : "启用" }}</el-button
                ></template
              ></el-table-column
            ></el-table
          ></el-card
        ></el-tab-pane
      ><el-tab-pane label="推荐规则配置"
        ><el-card
          ><el-table :data="configs"
            ><el-table-column
              prop="description"
              label="配置项"
              min-width="300"
            /><el-table-column label="阈值" width="220"
              ><template #default="{ row }"
                ><el-input v-model="row.configValue"
                  ><template #append
                    ><el-button @click="save(row)">保存</el-button></template
                  ></el-input
                ></template
              ></el-table-column
            ></el-table
          ></el-card
        ></el-tab-pane
      ></el-tabs
    >
  </div>
</template>

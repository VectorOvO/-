<script setup lang="ts">
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import {
  Bell,
  Clock,
  DataAnalysis,
  House,
  List,
  Setting,
  Star,
  User,
  Sunny,
  Moon,
  Reading,
} from "@element-plus/icons-vue";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
function logout() {
  auth.logout();
  router.push("/login");
}

// Theme Switcher Logic
const themes = [
  {
    name: "清新蓝绿 (默认)",
    primary: "#0d9488",
    rgb: "13, 148, 136",
    light: "#14b8a6",
    dark: "#0f766e",
    accent: "#0ea5e9",
  },
  {
    name: "优雅紫罗兰",
    primary: "#6366f1",
    rgb: "99, 102, 241",
    light: "#818cf8",
    dark: "#4f46e5",
    accent: "#c026d3",
  },
  {
    name: "元气橙黄",
    primary: "#f59e0b",
    rgb: "245, 158, 11",
    light: "#fbbf24",
    dark: "#d97706",
    accent: "#f43f5e",
  },
  {
    name: "少女粉黛",
    primary: "#ec4899",
    rgb: "236, 72, 153",
    light: "#f472b6",
    dark: "#db2777",
    accent: "#8b5cf6",
  },
  {
    name: "深邃海蓝",
    primary: "#0284c7",
    rgb: "2, 132, 199",
    light: "#38bdf8",
    dark: "#0369a1",
    accent: "#10b981",
  },
];

function applyTheme(index: number) {
  const theme = themes[index];
  const root = document.documentElement;
  root.style.setProperty("--color-primary", theme.primary);
  root.style.setProperty("--color-primary-rgb", theme.rgb);
  root.style.setProperty("--color-primary-light", theme.light);
  root.style.setProperty("--color-primary-dark", theme.dark);
  root.style.setProperty("--color-accent", theme.accent);
  localStorage.setItem("smart-study-theme", index.toString());
}

import { onMounted, ref } from "vue";

const isDark = ref(false);
function toggleDark() {
  isDark.value = !isDark.value;
  const html = document.documentElement;
  if (isDark.value) html.classList.add("dark");
  else html.classList.remove("dark");
  localStorage.setItem("smart-study-dark", isDark.value ? "true" : "false");
}

onMounted(() => {
  const savedTheme = localStorage.getItem("smart-study-theme");
  if (savedTheme) applyTheme(parseInt(savedTheme));

  const savedDark = localStorage.getItem("smart-study-dark");
  if (
    savedDark === "true" ||
    (savedDark === null &&
      window.matchMedia("(prefers-color-scheme: dark)").matches)
  ) {
    isDark.value = true;
    document.documentElement.classList.add("dark");
  }
});
</script>

<template>
  <el-container class="app-shell drawer-shell is-sidebar-collapsed">
    <el-aside width="60px" class="sidebar drawer-sidebar">
      <div class="drawer-flyout" aria-hidden="true" />
      <el-menu :default-active="route.path" router class="nav drawer-nav">
        <el-menu-item index="/dashboard"
          ><el-icon><House /></el-icon
          ><span class="menu-text">学习工作台</span></el-menu-item
        >
        <el-menu-item index="/focus"
          ><el-icon><Clock /></el-icon
          ><span class="menu-text">专注学习</span></el-menu-item
        >
        <el-menu-item index="/goals"
          ><el-icon><Star /></el-icon
          ><span class="menu-text">目标与计划</span></el-menu-item
        >
        <el-menu-item index="/tasks"
          ><el-icon><List /></el-icon
          ><span class="menu-text">任务中心</span></el-menu-item
        >
        <el-menu-item index="/analytics"
          ><el-icon><DataAnalysis /></el-icon
          ><span class="menu-text">学习数据</span></el-menu-item
        >
        <el-menu-item index="/recommendations"
          ><el-icon><Bell /></el-icon
          ><span class="menu-text">消息与建议</span></el-menu-item
        >
        <el-menu-item index="/profile"
          ><el-icon><User /></el-icon
          ><span class="menu-text">个人中心</span></el-menu-item
        >
        <template v-if="auth.isAdmin"
          ><div class="menu-label">系统管理</div>
          <el-menu-item index="/admin"
            ><el-icon><Setting /></el-icon
            ><span class="menu-text">管理控制台</span></el-menu-item
          ></template
        >
      </el-menu>
    </el-aside>
    <el-container class="drawer-main" style="margin-left: 60px">
      <el-header class="topbar">
        <div class="topbar-left">
          <div class="header-logo-frame">
            <el-icon size="26" color="var(--color-primary)"
              ><Reading
            /></el-icon>
          </div>
          <span class="welcome"
            >{{ auth.user?.nickname }}，今天也要稳步前进</span
          >
        </div>
        <div class="top-actions">
          <el-dropdown @command="applyTheme">
            <el-button circle text
              ><div
                style="
                  width: 16px;
                  height: 16px;
                  border-radius: 50%;
                  background: var(--color-primary);
                "
              ></div
            ></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="(t, index) in themes"
                  :key="index"
                  :command="index"
                >
                  <div style="display: flex; align-items: center; gap: 10px">
                    <div
                      :style="{
                        width: '14px',
                        height: '14px',
                        borderRadius: '50%',
                        background: t.primary,
                      }"
                    ></div>
                    {{ t.name }}
                  </div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-tooltip content="黑夜模式" placement="bottom"
            ><el-button circle text @click="toggleDark"
              ><el-icon
                ><Sunny v-if="!isDark" /><Moon v-else /></el-icon></el-button
          ></el-tooltip>
          <el-tooltip content="通知中心" placement="bottom"
            ><el-button circle text @click="router.push('/notifications')"
              ><el-icon><Bell /></el-icon></el-button
          ></el-tooltip>
          <el-dropdown
            ><span class="user-chip"
              ><el-avatar :size="34">{{
                auth.user?.nickname?.slice(0, 1)
              }}</el-avatar
              >{{ auth.user?.username }}</span
            ><template #dropdown
              ><el-dropdown-menu
                ><el-dropdown-item @click="router.push('/profile')"
                  >个人中心</el-dropdown-item
                ><el-dropdown-item divided @click="logout"
                  >退出登录</el-dropdown-item
                ></el-dropdown-menu
              ></template
            ></el-dropdown
          >
        </div>
      </el-header>
      <el-main class="content"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

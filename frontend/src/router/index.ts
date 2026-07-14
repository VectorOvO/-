import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../stores/auth";
const routes = [
  {
    path: "/login",
    component: () => import("../views/LoginView.vue"),
    meta: { public: true },
  },
  {
    path: "/register",
    component: () => import("../views/RegisterView.vue"),
    meta: { public: true },
  },
  {
    path: "/403",
    component: () => import("../views/StatusView.vue"),
    props: { code: "403", title: "没有访问权限" },
    meta: { public: true },
  },
  {
    path: "/",
    component: () => import("../layouts/MainLayout.vue"),
    children: [
      { path: "", redirect: "/dashboard" },
      {
        path: "dashboard",
        component: () => import("../views/DashboardView.vue"),
      },
      {
        path: "focus/:taskId?",
        component: () => import("../views/FocusView.vue"),
      },
      { path: "subjects", component: () => import("../views/SubjectView.vue") },
      { path: "goals", component: () => import("../views/GoalView.vue") },
      { path: "plans/:id?", component: () => import("../views/PlanView.vue") },
      { path: "tasks", component: () => import("../views/TaskView.vue") },
      {
        path: "today",
        component: () => import("../views/TaskView.vue"),
        props: { todayOnly: true },
      },
      { path: "records", component: () => import("../views/RecordView.vue") },
      {
        path: "analytics",
        component: () => import("../views/AnalyticsView.vue"),
      },
      {
        path: "recommendations",
        component: () => import("../views/RecommendationView.vue"),
      },
      {
        path: "notifications",
        component: () => import("../views/NotificationView.vue"),
      },
      { path: "profile", component: () => import("../views/ProfileView.vue") },
      {
        path: "admin",
        component: () => import("../views/AdminView.vue"),
        meta: { admin: true },
      },
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import("../views/StatusView.vue"),
    props: { code: "404", title: "页面不存在" },
    meta: { public: true },
  },
];
const router = createRouter({ history: createWebHistory(), routes });
router.beforeEach(async (to) => {
  const auth = useAuthStore();
  if (!to.meta.public && !auth.token) return "/login";
  if (to.meta.admin && !auth.isAdmin) return "/403";
  if (to.path === "/login" && auth.token) return "/dashboard";
  return true;
});
export default router;

import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { api } from "../api/http";
import type { User } from "../types";
export const useAuthStore = defineStore("auth", () => {
  const token = ref(localStorage.getItem("smart-study-token") || "");
  const user = ref<User | null>(
    JSON.parse(
      localStorage.getItem("smart-study-user") || "null",
    ) as User | null,
  );
  const isAdmin = computed(() => user.value?.role === "ADMIN");
  async function login(username: string, password: string) {
    const data = await api<{ token: string; user: User }>({
      url: "/auth/login",
      method: "POST",
      data: { username, password },
    });
    token.value = data.token;
    user.value = data.user;
    localStorage.setItem("smart-study-token", data.token);
    localStorage.setItem("smart-study-user", JSON.stringify(data.user));
  }
  async function loadMe() {
    user.value = await api<User>({ url: "/auth/me" });
    localStorage.setItem("smart-study-user", JSON.stringify(user.value));
  }
  function logout() {
    token.value = "";
    user.value = null;
    localStorage.removeItem("smart-study-token");
    localStorage.removeItem("smart-study-user");
  }
  return { token, user, isAdmin, login, loadMe, logout };
});

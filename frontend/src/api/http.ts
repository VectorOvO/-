import axios from "axios";
import { ElMessage } from "element-plus";
import router from "../router";
import type { ApiResponse } from "../types";
const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 12000,
});
http.interceptors.request.use((c) => {
  const token = localStorage.getItem("smart-study-token");
  if (token) c.headers.Authorization = `Bearer ${token}`;
  return c;
});
http.interceptors.response.use(
  (r) => {
    const body = r.data as ApiResponse<unknown>;
    if (body.code !== 0) {
      ElMessage.error(body.message);
      return Promise.reject(new Error(body.message));
    }
    return r;
  },
  (e) => {
    const message =
      (e.response?.data as ApiResponse<unknown> | undefined)?.message ||
      "网络请求失败";
    ElMessage.error(message);
    if (e.response?.status === 401) {
      localStorage.removeItem("smart-study-token");
      localStorage.removeItem("smart-study-user");
      if (router.currentRoute.value.path != "/login") router.push("/login");
    }
    return Promise.reject(e);
  },
);
export async function api<T = never>(
  config: Parameters<typeof http.request>[0],
): Promise<T> {
  const res = await http.request<ApiResponse<T>>(config);
  return res.data.data;
}
export default http;

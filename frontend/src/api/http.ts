import axios from "axios";
import { useAuthStore } from "../store/auth";
import { useOrgStore } from "../store/org";
import pinia from "../store/pinia";

export interface ApiResponse<T> {
  success: boolean;
  code: string;
  message: string;
  data: T;
  timestamp: string;
}

export const http = axios.create({
  baseURL: "/asset/api",
  timeout: 10000
});

http.interceptors.request.use((config) => {
  const auth = useAuthStore(pinia);
  if (auth.token) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${auth.token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response && error.response.status === 401) {
      const auth = useAuthStore(pinia);
      auth.clear();
      const orgStore = useOrgStore(pinia);
      orgStore.clear();
      const basePath = import.meta.env.BASE_URL || "/";
      window.location.href = `${basePath}login`;
    }
    return Promise.reject(error);
  }
);

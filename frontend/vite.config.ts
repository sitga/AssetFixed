import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
  base: "/asset/",
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      "/asset/api": {
        target: "http://localhost:8080",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/asset\/api/, "/api")
      }
    }
  }
});

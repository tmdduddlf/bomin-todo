import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
  plugins: [vue()],
  define: {
    __BUILD_TIME__: JSON.stringify(new Date().toISOString()),
  },
  server: {
    host: true,
    port: 5173,
    strictPort: true,
    proxy: {
      "/api": {
        target: "http://localhost:8081",
        changeOrigin: true
      },
      "/v1": {
        target: "http://localhost:8081",
        changeOrigin: true
      },
      "/__patchbook": {
        target: "http://localhost:8081",
        changeOrigin: true
      }
    }
  }
});

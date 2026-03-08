import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

const devPort = Number(process.env.VITE_PORT || "5175");
const apiTarget = process.env.VITE_API_TARGET || "http://localhost:8085";

export default defineConfig({
  plugins: [vue()],
  define: {
    __BUILD_TIME__: JSON.stringify(new Date().toISOString()),
  },
  server: {
    host: true,
    port: devPort,
    strictPort: true,
    proxy: {
      "/api": {
        target: apiTarget,
        changeOrigin: true
      },
      "/sentence-images": {
        target: apiTarget,
        changeOrigin: true
      },
      "/v1": {
        target: apiTarget,
        changeOrigin: true
      },
      "/__patchbook": {
        target: apiTarget,
        changeOrigin: true
      }
    }
  }
});

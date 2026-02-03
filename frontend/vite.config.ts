import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
  plugins: [vue()],
  define: {
    __BUILD_TIME__: JSON.stringify(new Date().toISOString()),
  },
  server: {
    host: true,
    port: 5175,
    strictPort: true,
    proxy: {
      "/api": {
        target: "http://localhost:8085",
        changeOrigin: true
      },
      "/sentence-images": {
        target: "http://localhost:8085",
        changeOrigin: true
      },
      "/v1": {
        target: "http://localhost:8085",
        changeOrigin: true
      },
      "/__patchbook": {
        target: "http://localhost:8085",
        changeOrigin: true
      }
    }
  }
});

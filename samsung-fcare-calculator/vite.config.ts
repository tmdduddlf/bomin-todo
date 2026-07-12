import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5177,
    proxy: {
      '/api': {
        target: 'https://direct.samsunglife.com',
        changeOrigin: true,
        secure: true,
        headers: {
          origin: 'https://direct.samsunglife.com',
          referer: 'https://direct.samsunglife.com/fcare.eds'
        }
      },
      '/recommend-api': {
        target: 'http://127.0.0.1:8085',
        changeOrigin: true,
        rewrite: function rewriteRecommendPath(path) {
          return path.replace(/^\/recommend-api/, '')
        }
      }
    }
  }
})

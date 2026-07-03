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
      }
    }
  }
})

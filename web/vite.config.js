import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5178,
    proxy: {
      '/api': 'http://127.0.0.1:8090',
      '/uploads': 'http://127.0.0.1:8090',
      '/actuator': 'http://127.0.0.1:8090'
    }
  },
  build: {
    outDir: 'dist',
    emptyOutDir: true
  }
})

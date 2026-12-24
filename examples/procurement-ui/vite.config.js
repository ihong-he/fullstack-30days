import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const target = mode === 'lab' ? 'http://127.0.0.1:8081' : 'http://127.0.0.1:8080'
  return {
    plugins: [vue()],
    server: {
      proxy: { '/api': { target, changeOrigin: true } },
    },
  }
})

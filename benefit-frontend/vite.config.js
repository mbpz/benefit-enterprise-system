import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [
    vue()
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: '@use "@/styles/index.scss" as *;',
      },
    },
  },
  build: {
    target: 'es2019'
  },
  // 强制转译所有 node_modules 中可能包含新语法的包
  optimizeDeps: {
    include: ['vue', 'pinia', 'vant']
  },
  esbuild: {
    supported: {
      'top-level-await': true
    }
  }
})
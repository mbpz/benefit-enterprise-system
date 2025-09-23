import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [
    vue(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 3002, // 管理后台端口
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 代理到后端API
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '/api'), // 保持/api路径
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('proxy error', err);
            res.writeHead(200, {
              'Content-Type': 'application/json',
            });
            res.end(JSON.stringify({ code: 200, data: {}, message: 'Mock data' }));
          });
        }
      },
    },
  },
  css: {
    preprocessorOptions: {
      scss: {
        // 移除additionalData以避免内存问题
        // additionalData: '@use "@/styles/index.scss" as *;',
      },
    },
  },
})
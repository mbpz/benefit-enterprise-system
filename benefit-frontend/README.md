# 本地运行 benefit-frontend 前端项目

## 环境要求

- Node.js 版本建议为 **14.x** 或更高
- 推荐使用 [pnpm](https://pnpm.io/zh/installation) 或 [npm](https://www.npmjs.com/) 作为包管理工具
- 建议使用现代浏览器（如 Chrome、Edge）

## 安装依赖

请先切换到 `benefit-frontend` 目录下，然后执行：

```bash
# 使用 npm 安装依赖
npm install

# 或使用 pnpm 安装依赖（推荐）
pnpm install
```

## 启动命令

```bash
# 启动开发服务器
npm run dev

# 或使用 pnpm
pnpm dev
```

## 构建命令

```bash
# 构建生产版本
npm run build

# 或使用 pnpm
pnpm build
```

## 访问地址

- 开发服务器: http://localhost:3000
- 生产构建: 构建后的文件在 `dist` 目录中

## 技术栈

- Vue 3.2.47
- Vue Router 4.3.0
- Pinia 2.0.36 (状态管理)
- Vant 4.8.1 (移动端 UI 组件库)
- Axios 1.6.8 (HTTP 客户端)
- Vite 2.9.17 (构建工具)

## 常见问题

- 如果端口 3000 被占用，Vite 会自动选择其他可用端口
- 安装依赖缓慢时，可配置国内镜像源：
  ```bash
  npm config set registry https://registry.npmmirror.com
  ```
- 如果遇到 "No space left on device" 错误，请清理磁盘空间（当前磁盘使用率99%）
- 如果遇到 "__dirname is not defined" 错误，已修复为使用 `fileURLToPath` 和 `import.meta.url`

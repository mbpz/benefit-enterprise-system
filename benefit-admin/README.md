# 本地运行 benefit-admin 管理端

## 环境要求

- Node.js 版本建议为 **14.x**（避免使用 16 及以上版本，确保依赖兼容性）
- 推荐使用 [pnpm](https://pnpm.io/zh/installation) 或 [npm](https://www.npmjs.com/) 作为包管理工具
- 建议使用现代浏览器（如 Chrome、Edge）

## 注意事项

- 安装依赖前请确保已切换至 `benefit-admin` 目录
- 如遇依赖安装缓慢，可配置国内镜像源（如淘宝源）
- 若本地已安装 Node.js 16+，建议使用 [nvm](https://github.com/nvm-sh/nvm) 降级至 14.x
- 项目依赖锁定在 `package.json` 中指定的版本，避免随意升级依赖

## 安装依赖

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

# 预览生产构建
npm run preview

# 或使用 pnpm
pnpm build
pnpm preview
```

## 访问地址

- 开发服务器: http://localhost:3002
- 生产构建: 构建后的文件在 `dist` 目录中

**注意**: Vite会自动选择可用端口，当前运行在端口3002

## 技术栈

- Vue 3.2.47
- Vue Router 4.1.6
- Pinia 2.0.36 (状态管理)
- Element Plus 2.3.9 (桌面端 UI 组件库)
- Axios 1.6.8 (HTTP 客户端)
- Vite 2.9.17 (构建工具)
- Sass 1.58.3 (CSS 预处理器)

## 常见问题

- 如果端口 5173 被占用，Vite 会自动选择其他可用端口
- 安装依赖缓慢时，可配置国内镜像源：
  ```bash
  npm config set registry https://registry.npmmirror.com
  ```
- 如遇到 Node.js 版本兼容性问题，建议使用 nvm 管理 Node.js 版本：
  ```bash
  nvm install 14
  nvm use 14
  ```
- 如果遇到 "No space left on device" 错误，请清理磁盘空间（当前磁盘使用率99%）
- 如果遇到 "__dirname is not defined" 错误，已修复为使用 `fileURLToPath` 和 `import.meta.url`
- 如果遇到 API 导入错误，已修复所有缺失的 API 方法和 setupAxios 函数
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import App from './App.vue'
import router from './router'
import { setupAxios } from './utils/axios'
import './styles/index.scss'

// 创建应用
const app = createApp(App)
const pinia = createPinia()

// 配置Axios拦截器（含登录认证）
setupAxios()

// 注册插件
app.use(pinia)
app.use(router)
app.use(ElementPlus, { 
  locale: zhCn,
  size: 'small' // 全局组件尺寸
})

// 路由守卫（验证管理员登录）
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

app.mount('#app')
console.log('💻 企业福利系统PC管理端启动成功！')
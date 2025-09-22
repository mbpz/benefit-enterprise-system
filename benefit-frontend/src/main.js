import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import { Toast, Dialog, Loading, AddressList, AddressEdit } from 'vant'
import 'vant/lib/index.css'

// 导入根组件和路由配置
import App from './App.vue'
import routes from './router'
import { setupAxios } from './utils/axios'

// 创建应用实例
const app = createApp(App)
const pinia = createPinia()
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 配置Axios拦截器
setupAxios()

// 注册全局组件
app.use(pinia)
app.use(router)
app.use(Toast)
app.use(Dialog)
app.use(Loading)
app.use(AddressList)
app.use(AddressEdit)

// 路由守卫：验证登录状态
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  // 判断是否需要登录
  if (to.meta.requireAuth && !token) {
    Dialog.alert({
      message: '请先登录',
      confirmText: '去登录'
    }).then(() => {
      next('/auth')
    })
    return
  }
  next()
})

// 挂载应用
app.mount('#app')
console.log('🎉 企业福利系统前端启动成功！')
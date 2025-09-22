import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

// 创建Axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器（添加token）
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    ElMessage.error('请求参数错误: ' + error.message)
    return Promise.reject(error)
  }
)

// 响应拦截器（处理错误）
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '操作失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    // 401处理（未授权）
    if (error.response && error.response.status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      ElMessageBox.alert('登录已过期，请重新登录', '提示', {
        confirmButtonText: '确定',
        callback: () => {
          window.location.href = '/login'
        }
      })
    } else {
      ElMessage.error('网络错误: ' + error.message)
    }
    return Promise.reject(error)
  }
)

// 设置Axios（供main.js调用）
export function setupAxios() {
  // 这里可以添加全局的Axios配置
  console.log('Axios拦截器已设置')
}

export default service
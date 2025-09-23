import axios from 'axios'
import { Toast } from 'vant'
import { useUserStore } from '@/store/user'

// 创建axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    // 添加token
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data
    
    // 成功响应
    if (res.code === 200) {
      return res
    }
    
    // 业务错误处理
    Toast(res.message || '操作失败')
    return Promise.reject(new Error(res.message || 'Error'))
  },
  (error) => {
    console.error('响应错误', error)
    
    // 401 - 未授权
    if (error.response && error.response.status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      window.location.href = '/auth'
    }
    
    // 网络错误提示
    Toast(error.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

// 设置axios配置
export function setupAxios() {
  // 这里可以添加全局的axios配置
  console.log('Axios setup completed')
}

export default service
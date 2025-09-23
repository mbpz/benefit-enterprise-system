import request from '@/utils/axios'

// 管理员登录
export function adminLogin(data) {
  return request({
    url: '/api/auth/admin/login',
    method: 'post',
    data
  })
}

// 获取管理员信息
export function getAdminInfo() {
  return request({
    url: '/api/auth/admin/info',
    method: 'post',
    data: {
      token: localStorage.getItem('token')
    }
  })
}
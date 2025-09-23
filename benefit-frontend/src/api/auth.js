import request from '@/utils/axios'

// 微信授权登录
export function login(code) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data: { code }
  })
}

// 通过授权码登录
export function loginByCode(code) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data: { code }
  })
}

// 获取微信授权URL
export function getWechatAuthUrl(data) {
  return request({
    url: '/api/wechat/auth/url',
    method: 'post',
    data
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/api/user/info',
    method: 'post',
    data: {
      token: localStorage.getItem('token')
    }
  })
}
import request from '@/utils/axios'

// 创建订单
export function createOrder(data) {
  return request({
    url: '/api/order',
    method: 'post',
    data
  })
}

// 获取订单详情
export function getOrderDetail(orderNo) {
  return request({
    url: `/api/order/${orderNo}`,
    method: 'get'
  })
}

// 获取用户订单列表
export function getUserOrders() {
  return request({
    url: '/api/order',
    method: 'get'
  })
}

// 取消订单
export function cancelOrder(orderNo) {
  return request({
    url: `/api/order/${orderNo}/cancel`,
    method: 'patch'
  })
}

// 创建微信支付订单
export function createPayOrder(data) {
  return request({
    url: '/api/wechat/pay/create',
    method: 'post',
    data
  })
}
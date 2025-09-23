import request from '@/utils/axios'

// 创建订单
export function createOrder(data) {
  return request({
    url: '/api/order/create',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      orderRequest: data
    }
  })
}

// 获取订单详情
export function getOrderDetail(orderNo) {
  return request({
    url: '/api/order/detail',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      orderNo
    }
  })
}

// 获取用户订单列表
export function getUserOrders() {
  return request({
    url: '/api/order/list',
    method: 'post',
    data: {
      token: localStorage.getItem('token')
    }
  })
}

// 取消订单
export function cancelOrder(orderNo) {
  return request({
    url: '/api/order/cancel',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      orderNo
    }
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
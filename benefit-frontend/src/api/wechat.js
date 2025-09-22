import request from '@/utils/axios'

// 获取微信JS-SDK配置
export function getWechatConfig(url) {
  return request({
    url: '/wechat/config',
    method: 'post',
    data: { url }
  })
}

// 创建微信支付订单
export function createPayOrder(data) {
  return request({
    url: '/wechat/pay/create',
    method: 'post',
    data
  })
}

// 支付结果通知
export function payNotify(data) {
  return request({
    url: '/wechat/pay/notify',
    method: 'post',
    data
  })
}
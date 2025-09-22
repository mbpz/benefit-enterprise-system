import request from '@/utils/axios'

// 获取购物车列表
export function getCartList() {
  return request({
    url: '/api/cart',
    method: 'get'
  })
}

// 添加商品到购物车
export function addToCart(productId, quantity) {
  return request({
    url: '/api/cart',
    method: 'post',
    data: { productId, quantity }
  })
}

// 更新购物车商品数量
export function updateCart(productId, quantity) {
  return request({
    url: `/api/cart/${productId}`,
    method: 'put',
    data: { quantity }
  })
}

// 从购物车移除商品
export function removeFromCart(productId) {
  return request({
    url: `/api/cart/${productId}`,
    method: 'delete'
  })
}

// 清空购物车
export function clearCart() {
  return request({
    url: '/api/cart/clear',
    method: 'delete'
  })
}
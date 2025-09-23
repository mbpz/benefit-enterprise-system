import request from '@/utils/axios'

// 获取购物车列表（改为POST）
export function getCartList() {
  return request({
    url: '/api/cart/list',
    method: 'post',
    data: { token: localStorage.getItem('token') }
  })
}

// 添加商品到购物车
export function addToCart(productId, quantity) {
  return request({
    url: '/api/cart/add',
    method: 'post',
    data: { 
      token: localStorage.getItem('token'),
      productId, 
      quantity 
    }
  })
}

// 更新购物车商品数量（改为POST）
export function updateCart(productId, quantity) {
  return request({
    url: '/api/cart/update-quantity',
    method: 'post',
    data: { 
      token: localStorage.getItem('token'),
      productId, 
      quantity 
    }
  })
}

// 从购物车移除商品（改为POST）
export function removeFromCart(productId) {
  return request({
    url: '/api/cart/remove',
    method: 'post',
    data: { 
      token: localStorage.getItem('token'),
      productId 
    }
  })
}

// 清空购物车（改为POST）
export function clearCart() {
  return request({
    url: '/api/cart/clear',
    method: 'post',
    data: { token: localStorage.getItem('token') }
  })
}
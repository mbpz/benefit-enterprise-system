import request from '@/utils/axios'

// 获取商品分类树（改为POST）
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'post'
  })
}

// 获取商品列表（改为POST）
export function getProductList(params) {
  return request({
    url: '/api/products/list',
    method: 'post',
    data: params
  })
}

// 获取商品详情（改为POST）
export function getProductDetail(id) {
  return request({
    url: '/api/products/detail',
    method: 'post',
    data: { id }
  })
}
import request from '@/utils/axios'

// 获取分类树
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'post'
  })
}

// 创建分类
export function createCategory(data) {
  return request({
    url: '/api/categories/create',
    method: 'post',
    data
  })
}

// 更新分类
export function updateCategory(id, data) {
  return request({
    url: '/api/categories/update',
    method: 'post',
    data: { id, ...data }
  })
}

// 删除分类
export function deleteCategory(id) {
  return request({
    url: '/api/categories/delete',
    method: 'post',
    data: { id }
  })
}

// 获取可用商品（用于关联到分类）
export function getAvailableProducts(params) {
  return request({
    url: '/api/products/available',
    method: 'post',
    data: params
  })
}

// 搜索商品（根据商品编码）
export function searchProducts(params) {
  return request({
    url: '/api/products/search',
    method: 'post',
    data: params
  })
}

// 关联商品到分类
export function linkProductsToCategory(categoryId, productIds) {
  return request({
    url: '/api/categories/link-products',
    method: 'post',
    data: { categoryId, productIds }
  })
}

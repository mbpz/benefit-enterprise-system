import request from '@/utils/axios'

// 获取分类树
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'get'
  })
}

// 创建分类
export function createCategory(data) {
  return request({
    url: '/api/categories',
    method: 'post',
    data
  })
}

// 更新分类
export function updateCategory(id, data) {
  return request({
    url: `/api/categories/${id}`,
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id) {
  return request({
    url: `/api/categories/${id}`,
    method: 'delete'
  })
}

// 获取可用商品（用于关联到分类）
export function getAvailableProducts(params) {
  return request({
    url: '/api/products/available',
    method: 'get',
    params
  })
}

// 关联商品到分类
export function linkProductsToCategory(categoryId, productIds) {
  return request({
    url: `/api/categories/${categoryId}/products`,
    method: 'post',
    data: { productIds }
  })
}

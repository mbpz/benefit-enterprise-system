import request from '@/utils/axios'

// 获取商品列表
export function getProductList(params) {
  return request({
    url: '/api/products',
    method: 'get',
    params
  })
}

// 获取商品详情
export function getProductDetail(id) {
  return request({
    url: `/api/products/${id}`,
    method: 'get'
  })
}

// 创建商品
export function createProduct(data) {
  return request({
    url: '/api/products',
    method: 'post',
    data
  })
}

// 更新商品
export function updateProduct(id, data) {
  return request({
    url: `/api/products/${id}`,
    method: 'put',
    data
  })
}

// 上下架商品
export function updateProductStatus(id, status) {
  return request({
    url: `/api/products/${id}/status`,
    method: 'patch',
    params: { status }
  })
}

// 删除商品
export function deleteProduct(id) {
  return request({
    url: `/api/products/${id}`,
    method: 'delete'
  })
}

// 批量更新商品状态
export function batchUpdateProductStatus(ids, status) {
  return request({
    url: '/api/products/batch-status',
    method: 'patch',
    data: { ids, status }
  })
}

// 获取商品关联的项目
export function getProjectsForProduct(productId) {
  return request({
    url: `/api/products/${productId}/projects`,
    method: 'get'
  })
}

// 关联商品到项目
export function linkProductToProjects(productId, projectIds) {
  return request({
    url: `/api/products/${productId}/projects`,
    method: 'post',
    data: { projectIds }
  })
}

// 获取分类树（从product.js导入到其他文件使用）
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'get'
  })
}
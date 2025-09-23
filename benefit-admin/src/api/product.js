import request from '@/utils/axios'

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

// 创建商品
export function createProduct(data) {
  return request({
    url: '/api/products/create',
    method: 'post',
    data
  })
}

// 更新商品（改为POST）
export function updateProduct(id, data) {
  data.id = id
  return request({
    url: '/api/products/update',
    method: 'post',
    data
  })
}

// 上下架商品（改为POST）
export function updateProductStatus(id, status) {
  return request({
    url: '/api/products/toggle-status',
    method: 'post',
    data: { id, status }
  })
}

// 删除商品（改为POST）
export function deleteProduct(id) {
  return request({
    url: '/api/products/delete',
    method: 'post',
    data: { id }
  })
}

// 批量更新商品状态（改为POST）
export function batchUpdateProductStatus(ids, status) {
  return request({
    url: '/api/products/batch-status',
    method: 'post',
    data: { ids, status }
  })
}

// 获取商品关联的项目（改为POST）
export function getProjectsForProduct(productId) {
  return request({
    url: '/api/products/projects',
    method: 'post',
    data: { productId }
  })
}

// 关联商品到项目
export function linkProductToProjects(productId, projectIds) {
  return request({
    url: '/api/products/link-projects',
    method: 'post',
    data: { productId, projectIds }
  })
}

// 获取分类树（改为POST）
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'post'
  })
}
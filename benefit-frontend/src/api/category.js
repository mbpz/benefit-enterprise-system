import request from '@/utils/axios'

// 获取分类列表
export function getCategoryList() {
  return request({
    url: '/api/categories',
    method: 'get'
  })
}

// 获取分类树
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'get'
  })
}

// 获取分类详情
export function getCategoryDetail(id) {
  return request({
    url: `/api/categories/${id}`,
    method: 'get'
  })
}

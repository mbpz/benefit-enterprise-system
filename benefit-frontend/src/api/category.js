import request from '@/utils/axios'

// 获取分类列表（改为POST）
export function getCategoryList() {
  return request({
    url: '/api/categories/list',
    method: 'post'
  })
}

// 获取分类树（改为POST）
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'post'
  })
}

// 获取分类详情（改为POST）
export function getCategoryDetail(id) {
  return request({
    url: '/api/categories/detail',
    method: 'post',
    data: { id }
  })
}

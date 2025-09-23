import request from '@/utils/axios'

// 获取项目列表（改为POST）
export function getProjectList(params) {
  return request({
    url: '/api/projects/list',
    method: 'post',
    data: params
  })
}

// 获取项目详情（改为POST）
export function getProjectDetail(id) {
  return request({
    url: '/api/projects/detail',
    method: 'post',
    data: { id }
  })
}

// 创建项目
export function createProject(data) {
  return request({
    url: '/api/projects/create',
    method: 'post',
    data
  })
}

// 更新项目（改为POST）
export function updateProject(id, data) {
  data.id = id
  return request({
    url: '/api/projects/update',
    method: 'post',
    data
  })
}

// 上下架项目（改为POST）
export function updateProjectStatus(id, status) {
  return request({
    url: '/api/projects/toggle-status',
    method: 'post',
    data: { id, status }
  })
}

// 获取项目参与员工（改为POST）
export function getProjectParticipants(projectId, params) {
  return request({
    url: '/api/projects/participants',
    method: 'post',
    data: { projectId, ...params }
  })
}

// 添加参与员工
export function addParticipant(projectId, data) {
  return request({
    url: '/api/projects/add-participant',
    method: 'post',
    data: { projectId, ...data }
  })
}

// 批量删除参与员工（改为POST）
export function batchDeleteParticipants(projectId, phones) {
  return request({
    url: '/api/projects/batch-delete-participants',
    method: 'post',
    data: { projectId, phones }
  })
}

// 获取分类树（改为POST）
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'post'
  })
}
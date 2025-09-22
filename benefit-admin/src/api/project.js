import request from '@/utils/axios'

// 获取项目列表
export function getProjectList(params) {
  return request({
    url: '/api/projects',
    method: 'get',
    params
  })
}

// 获取项目详情
export function getProjectDetail(id) {
  return request({
    url: `/api/projects/${id}`,
    method: 'get'
  })
}

// 创建项目
export function createProject(data) {
  return request({
    url: '/api/projects',
    method: 'post',
    data
  })
}

// 更新项目
export function updateProject(id, data) {
  return request({
    url: `/api/projects/${id}`,
    method: 'put',
    data
  })
}

// 上下架项目
export function updateProjectStatus(id, status) {
  return request({
    url: `/api/projects/${id}/status`,
    method: 'patch',
    params: { status }
  })
}

// 获取项目参与员工
export function getProjectParticipants(projectId, params) {
  return request({
    url: `/api/projects/${projectId}/participants`,
    method: 'get',
    params
  })
}

// 添加参与员工
export function addParticipant(projectId, data) {
  return request({
    url: `/api/projects/${projectId}/participants`,
    method: 'post',
    data
  })
}

// 批量删除参与员工
export function batchDeleteParticipants(projectId, phones) {
  return request({
    url: `/api/projects/${projectId}/participants/batch-delete`,
    method: 'delete',
    data: { phones }
  })
}

// 获取分类树（从project.js导入到其他文件使用）
export function getCategoryTree() {
  return request({
    url: '/api/categories/tree',
    method: 'get'
  })
}
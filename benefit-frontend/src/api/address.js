import request from '@/utils/axios'

// 获取地址列表
export function getAddressList() {
  return request({
    url: '/api/address',
    method: 'get'
  })
}

// 获取默认地址
export function getDefaultAddress() {
  return request({
    url: '/api/address/default',
    method: 'get'
  })
}

// 添加地址
export function addAddress(address) {
  return request({
    url: '/api/address',
    method: 'post',
    data: address
  })
}

// 更新地址
export function updateAddress(id, address) {
  return request({
    url: `/api/address/${id}`,
    method: 'put',
    data: address
  })
}

// 删除地址
export function deleteAddress(id) {
  return request({
    url: `/api/address/${id}`,
    method: 'delete'
  })
}

// 获取地址详情
export function getAddressDetail(id) {
  return request({
    url: `/api/address/${id}`,
    method: 'get'
  })
}

// 设置默认地址
export function setDefaultAddress(id) {
  return request({
    url: `/api/address/${id}/default`,
    method: 'patch'
  })
}
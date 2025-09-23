import request from '@/utils/axios'

// 获取地址列表
export function getAddressList() {
  return request({
    url: '/api/address/list',
    method: 'post',
    data: {
      token: localStorage.getItem('token')
    }
  })
}

// 获取默认地址
export function getDefaultAddress() {
  return request({
    url: '/api/address/default',
    method: 'post',
    data: {
      token: localStorage.getItem('token')
    }
  })
}

// 添加地址
export function addAddress(address) {
  return request({
    url: '/api/address/add',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      address
    }
  })
}

// 更新地址
export function updateAddress(id, address) {
  return request({
    url: '/api/address/update',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      id,
      address
    }
  })
}

// 删除地址
export function deleteAddress(id) {
  return request({
    url: '/api/address/delete',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      id
    }
  })
}

// 获取地址详情
export function getAddressDetail(id) {
  return request({
    url: '/api/address/detail',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      id
    }
  })
}

// 设置默认地址
export function setDefaultAddress(id) {
  return request({
    url: '/api/address/set-default',
    method: 'post',
    data: {
      token: localStorage.getItem('token'),
      id
    }
  })
}
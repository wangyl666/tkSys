import request from './index'

export function getUserPage(params) {
  return request({
    url: '/user/page',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}

export function saveUser(data) {
  return request({
    url: '/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/user/${id}`,
    method: 'delete'
  })
}

export function deleteUserBatch(ids) {
  return request({
    url: '/user/batch',
    method: 'delete',
    params: { ids: ids.join(',') }
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/user/reset-password/${id}`,
    method: 'post',
    params: { newPassword }
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/user/status/${id}`,
    method: 'post',
    params: { status }
  })
}

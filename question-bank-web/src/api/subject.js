import request from './index'

export function getSubjectList() {
  return request({
    url: '/subject/list',
    method: 'get'
  })
}

export function getSubjectPage(params) {
  return request({
    url: '/subject/page',
    method: 'get',
    params
  })
}

export function getSubjectById(id) {
  return request({
    url: `/subject/${id}`,
    method: 'get'
  })
}

export function saveSubject(data) {
  return request({
    url: '/subject',
    method: 'post',
    data
  })
}

export function updateSubject(data) {
  return request({
    url: '/subject',
    method: 'put',
    data
  })
}

export function deleteSubject(id) {
  return request({
    url: `/subject/${id}`,
    method: 'delete'
  })
}

export function deleteSubjectBatch(ids) {
  return request({
    url: '/subject/batch',
    method: 'delete',
    params: { ids: ids.join(',') }
  })
}

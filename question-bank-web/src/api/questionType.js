import request from './index'

export function getQuestionTypeList() {
  return request({
    url: '/question-type/list',
    method: 'get'
  })
}

export function getQuestionTypePage(params) {
  return request({
    url: '/question-type/page',
    method: 'get',
    params
  })
}

export function getQuestionTypeById(id) {
  return request({
    url: `/question-type/${id}`,
    method: 'get'
  })
}

export function saveQuestionType(data) {
  return request({
    url: '/question-type',
    method: 'post',
    data
  })
}

export function updateQuestionType(data) {
  return request({
    url: '/question-type',
    method: 'put',
    data
  })
}

export function deleteQuestionType(id) {
  return request({
    url: `/question-type/${id}`,
    method: 'delete'
  })
}

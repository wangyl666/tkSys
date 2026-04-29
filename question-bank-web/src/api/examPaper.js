import request from './index'

export function getExamPaperPage(params) {
  return request({
    url: '/exam-paper/page',
    method: 'get',
    params
  })
}

export function getExamPaperById(id) {
  return request({
    url: `/exam-paper/${id}`,
    method: 'get'
  })
}

export function getExamPaperQuestions(id) {
  return request({
    url: `/exam-paper/questions/${id}`,
    method: 'get'
  })
}

export function saveExamPaper(data) {
  return request({
    url: '/exam-paper',
    method: 'post',
    data
  })
}

export function updateExamPaper(data) {
  return request({
    url: '/exam-paper',
    method: 'put',
    data
  })
}

export function deleteExamPaper(id) {
  return request({
    url: `/exam-paper/${id}`,
    method: 'delete'
  })
}

export function updateExamPaperStatus(id, status) {
  return request({
    url: `/exam-paper/status/${id}`,
    method: 'post',
    params: { status }
  })
}

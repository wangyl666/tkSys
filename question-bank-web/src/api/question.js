import request from './index'

export function getQuestionPage(params) {
  return request({
    url: '/question/page',
    method: 'get',
    params
  })
}

export function getQuestionById(id) {
  return request({
    url: `/question/${id}`,
    method: 'get'
  })
}

export function saveQuestion(data) {
  return request({
    url: '/question',
    method: 'post',
    data
  })
}

export function updateQuestion(data) {
  return request({
    url: '/question',
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/question/${id}`,
    method: 'delete'
  })
}

export function deleteQuestionBatch(ids) {
  return request({
    url: '/question/batch',
    method: 'delete',
    params: { ids: ids.join(',') }
  })
}

export function previewImport(file, subjectId) {
  const formData = new FormData()
  formData.append('file', file)
  if (subjectId) {
    formData.append('subjectId', subjectId)
  }
  return request({
    url: '/question/import/preview',
    method: 'post',
    headers: { 'Content-Type': 'multipart/form-data' },
    data: formData
  })
}

export function confirmImport(questions, subjectId) {
  return request({
    url: '/question/import/confirm',
    method: 'post',
    params: { subjectId },
    data: questions
  })
}

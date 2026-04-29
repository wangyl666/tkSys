import request from './index'

export function getExamPublishPage(params) {
  return request({
    url: '/exam-publish/page',
    method: 'get',
    params
  })
}

export function getPublishedExams(params) {
  return request({
    url: '/exam-publish/published',
    method: 'get',
    params
  })
}

export function getExamPublishById(id) {
  return request({
    url: `/exam-publish/${id}`,
    method: 'get'
  })
}

export function getExamPublishQuestions(id) {
  return request({
    url: `/exam-publish/questions/${id}`,
    method: 'get'
  })
}

export function saveExamPublish(data) {
  return request({
    url: '/exam-publish',
    method: 'post',
    data
  })
}

export function updateExamPublish(data) {
  return request({
    url: '/exam-publish',
    method: 'put',
    data
  })
}

export function deleteExamPublish(id) {
  return request({
    url: `/exam-publish/${id}`,
    method: 'delete'
  })
}

export function publishExam(id) {
  return request({
    url: `/exam-publish/publish/${id}`,
    method: 'post'
  })
}

export function endExam(id) {
  return request({
    url: `/exam-publish/end/${id}`,
    method: 'post'
  })
}

import request from './index'

export function getMyExams(params) {
  return request({
    url: '/student-exam/my-exams',
    method: 'get',
    params
  })
}

export function getStudentExamById(id) {
  return request({
    url: `/student-exam/${id}`,
    method: 'get'
  })
}

export function startStudentExam(examPublishId) {
  return request({
    url: `/student-exam/start/${examPublishId}`,
    method: 'post'
  })
}

export function submitStudentExam(data) {
  return request({
    url: '/student-exam/submit',
    method: 'post',
    data
  })
}

export function getExamQuestionsWithAnswers(studentExamRecordId) {
  return request({
    url: `/student-exam/questions-with-answers/${studentExamRecordId}`,
    method: 'get'
  })
}

export function getExamAnswers(studentExamRecordId) {
  return request({
    url: `/student-exam/answers/${studentExamRecordId}`,
    method: 'get'
  })
}

export function getExamRecordsByPublishId(examPublishId, params) {
  return request({
    url: `/student-exam/records-by-publish/${examPublishId}`,
    method: 'get',
    params
  })
}

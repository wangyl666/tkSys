import request from './index'

export function getWrongQuestions(params) {
  return request({
    url: '/wrong-question/list',
    method: 'get',
    params
  })
}

export function markAsMastered(questionId) {
  return request({
    url: `/wrong-question/mark-mastered/${questionId}`,
    method: 'post'
  })
}

export function getWrongQuestionsForPractice(params) {
  return request({
    url: '/wrong-question/for-practice',
    method: 'get',
    params
  })
}

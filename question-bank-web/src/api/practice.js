import request from './index'

export function startPractice(data) {
  return request({
    url: '/practice/start',
    method: 'post',
    data
  })
}

export function submitPractice(data) {
  return request({
    url: '/practice/submit',
    method: 'post',
    data
  })
}

export function getPracticeRecords(params) {
  return request({
    url: '/practice/records',
    method: 'get',
    params
  })
}

export function getPracticeRecord(id) {
  return request({
    url: `/practice/record/${id}`,
    method: 'get'
  })
}

export function getPracticeDetails(practiceRecordId) {
  return request({
    url: `/practice/details/${practiceRecordId}`,
    method: 'get'
  })
}

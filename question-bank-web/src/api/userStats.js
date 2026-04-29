import request from './index'

export function getMyStats() {
  return request({
    url: '/user-stats/my-stats',
    method: 'get'
  })
}

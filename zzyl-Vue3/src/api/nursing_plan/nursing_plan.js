import request from '@/utils/request'

// 查询护理计划列表
export function listNursing_plan(query) {
  return request({
    url: '/nursing_plan/nursing_plan/list',
    method: 'get',
    params: query
  })
}

// 查询护理计划详细
export function getNursing_plan(id) {
  return request({
    url: '/nursing_plan/nursing_plan/' + id,
    method: 'get'
  })
}

// 新增护理计划
export function addNursing_plan(data) {
  return request({
    url: '/nursing_plan/nursing_plan',
    method: 'post',
    data: data
  })
}

// 修改护理计划
export function updateNursing_plan(data) {
  return request({
    url: '/nursing_plan/nursing_plan',
    method: 'put',
    data: data
  })
}

// 删除护理计划
export function delNursing_plan(id) {
  return request({
    url: '/nursing_plan/nursing_plan/' + id,
    method: 'delete'
  })
}

import request from '@/utils/request'

// 查询护理等级列表
export function listNursing_level(query) {
  return request({
    url: '/nursing_level/nursing_level/list',
    method: 'get',
    params: query
  })
}

// 查询护理等级详细
export function getNursing_level(id) {
  return request({
    url: '/nursing_level/nursing_level/' + id,
    method: 'get'
  })
}

// 新增护理等级
export function addNursing_level(data) {
  return request({
    url: '/nursing_level/nursing_level',
    method: 'post',
    data: data
  })
}

// 修改护理等级
export function updateNursing_level(data) {
  return request({
    url: '/nursing_level/nursing_level',
    method: 'put',
    data: data
  })
}

// 删除护理等级
export function delNursing_level(id) {
  return request({
    url: '/nursing_level/nursing_level/' + id,
    method: 'delete'
  })
}

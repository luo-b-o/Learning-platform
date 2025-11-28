import request from './request'

// 老师端：查询当前老师的作业列表
export function listTeacherAssignments(params) {
  return request({
    url: '/assignments/teacher',
    method: 'get',
    params
  })
}

// 通用：根据ID获取作业详情
export function getAssignment(id) {
  return request({
    url: `/assignments/${id}`,
    method: 'get'
  })
}

// 老师端：创建作业
export function createAssignment(data) {
  return request({
    url: '/assignments/teacher',
    method: 'post',
    data
  })
}

// 老师端：更新作业
export function updateAssignment(id, data) {
  return request({
    url: `/assignments/teacher/${id}`,
    method: 'put',
    data
  })
}

// 老师端：删除作业
export function deleteAssignment(id) {
  return request({
    url: `/assignments/teacher/${id}`,
    method: 'delete'
  })
}

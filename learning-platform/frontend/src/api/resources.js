import request from './request'

// 课程资源相关 API（课件上传、列表、删除）

export function uploadResource(formData) {
  return request({
    url: '/resources/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function listResources(params) {
  return request({
    url: '/resources',
    method: 'get',
    params
  })
}

export function deleteResource(id) {
  return request({
    url: `/resources/${id}`,
    method: 'delete'
  })
}

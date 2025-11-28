import request from './request'

export function getChaptersByCourse(courseId) {
  return request({
    url: '/chapters',
    method: 'get',
    params: { courseId }
  })
}

export function getChapter(id) {
  return request({
    url: `/chapters/${id}`,
    method: 'get'
  })
}

export function createChapter(data) {
  return request({
    url: '/chapters',
    method: 'post',
    data
  })
}

export function updateChapter(id, data) {
  return request({
    url: `/chapters/${id}`,
    method: 'put',
    data
  })
}

export function deleteChapter(id) {
  return request({
    url: `/chapters/${id}`,
    method: 'delete'
  })
}

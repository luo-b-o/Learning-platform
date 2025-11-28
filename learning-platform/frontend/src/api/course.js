import request from './request'

// 课程相关 API

// 获取当前教师的课程列表
export function getTeacherCourses() {
  return request({
    url: '/courses/teacher',
    method: 'get'
  })
}

// 获取公开/已发布课程列表（学生端）
export function getPublicCourses() {
  return request({
    url: '/courses',
    method: 'get'
  })
}

// 根据 ID 获取课程
export function getCourseById(id) {
  return request({
    url: `/courses/${id}`,
    method: 'get'
  })
}

// 创建课程
export function createCourse(data) {
  return request({
    url: '/courses',
    method: 'post',
    data
  })
}

// 更新课程
export function updateCourse(id, data) {
  return request({
    url: `/courses/${id}`,
    method: 'put',
    data
  })
}

// 删除课程
export function deleteCourse(id) {
  return request({
    url: `/courses/${id}`,
    method: 'delete'
  })
}

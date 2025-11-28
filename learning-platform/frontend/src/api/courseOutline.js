import request from './request'

// 学生端：获取课程大纲（包含章节和小节）
export function getCourseOutline(courseId) {
  return request({
    url: `/courses/${courseId}/outline`,
    method: 'get'
  })
}

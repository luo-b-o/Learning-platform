package com.learning.platform.service;

import com.learning.platform.model.Course;
import com.learning.platform.model.CourseOutlineDto;

import java.util.List;

public interface CourseService {

    /**
     * 创建课程
     */
    Course createCourse(Course course);

    /**
     * 更新课程
     */
    Course updateCourse(Course course);

    /**
     * 删除课程
     */
    boolean deleteCourse(Long id, Long teacherId, boolean isAdmin);

    /**
     * 根据ID获取课程
     */
    Course getCourseById(Long id);

    /**
     * 获取当前教师的课程列表
     */
    List<Course> getCoursesByTeacher(Long teacherId);

    /**
     * 获取所有已发布的课程（学生端/公开课程列表使用）
     */
    List<Course> getPublishedCourses();

    /**
     * 获取所有课程（管理员使用）
     */
    List<Course> getAllCoursesForAdmin();

    /**
     * 获取课程大纲：课程基本信息 + 章节/小节树形结构
     */
    CourseOutlineDto getCourseOutline(Long courseId);
}

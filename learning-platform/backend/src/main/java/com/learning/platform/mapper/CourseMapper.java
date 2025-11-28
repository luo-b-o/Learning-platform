package com.learning.platform.mapper;

import com.learning.platform.model.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseMapper {

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("id") Long id);

    Course selectById(@Param("id") Long id);

    int incrementEnrollCount(@Param("courseId") Long courseId);

    /**
     * 根据教师ID查询课程列表
     */
    List<Course> selectByTeacherId(@Param("teacherId") Long teacherId);

    /**
     * 查询所有已发布课程
     */
    List<Course> selectPublishedCourses();

    /**
     * 查询所有课程（管理员使用）
     */
    @Select("select * from course")
    List<Course> selectAllCourses();
}

package com.learning.platform.mapper;

import com.learning.platform.model.CourseResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseResourceMapper {

    int insert(CourseResource resource);

    int deleteById(@Param("id") Long id);

    int deleteByCourseId(@Param("courseId") Long courseId);

    CourseResource selectById(@Param("id") Long id);

    List<CourseResource> selectByCondition(@Param("courseId") Long courseId,
                                           @Param("chapterId") Long chapterId,
                                           @Param("sectionId") Long sectionId);
}

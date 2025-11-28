package com.learning.platform.mapper;

import com.learning.platform.model.CourseGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseGroupMapper {

    int insert(CourseGroup group);

    CourseGroup selectById(@Param("id") Long id);

    List<CourseGroup> selectAll();
}

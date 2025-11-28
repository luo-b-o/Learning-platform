package com.learning.platform.mapper;

import com.learning.platform.model.Assignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AssignmentMapper {

    Assignment selectById(@Param("id") Long id);

    List<Assignment> selectByTeacher(@Param("teacherId") Long teacherId,
                                     @Param("courseId") Long courseId);

    int insert(Assignment assignment);

    int update(Assignment assignment);

    int deleteById(@Param("id") Long id);
}

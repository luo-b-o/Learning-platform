package com.learning.platform.mapper;

import com.learning.platform.model.Chapter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChapterMapper {

    /**
     * 根据课程ID查询该课程下的所有章节，按 sort、id 排序
     */
    List<Chapter> selectByCourseId(@Param("courseId") Long courseId);

    Chapter selectById(@Param("id") Long id);

    int insert(Chapter chapter);

    int update(Chapter chapter);

    int deleteById(@Param("id") Long id);
}

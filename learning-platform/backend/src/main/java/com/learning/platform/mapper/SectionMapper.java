package com.learning.platform.mapper;

import com.learning.platform.model.Section;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SectionMapper {

    /**
     * 根据课程ID查询该课程下的所有小节，按 chapter_id、sort、id 排序
     */
    List<Section> selectByCourseId(@Param("courseId") Long courseId);

    Section selectById(@Param("id") Long id);

    int insert(Section section);

    int update(Section section);

    int deleteById(@Param("id") Long id);
}

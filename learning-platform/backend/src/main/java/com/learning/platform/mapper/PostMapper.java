package com.learning.platform.mapper;

import com.learning.platform.model.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {

    int insert(Post post);

    Post selectById(@Param("id") Long id);

    List<Post> selectByCondition(@Param("type") Integer type,
                                 @Param("courseId") Long courseId,
                                 @Param("sectionId") Long sectionId,
                                 @Param("groupId") Long groupId);
}

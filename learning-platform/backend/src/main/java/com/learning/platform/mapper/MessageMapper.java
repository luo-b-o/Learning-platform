package com.learning.platform.mapper;

import com.learning.platform.model.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MessageMapper {

    int insert(Message message);

    List<Message> selectInbox(@Param("receiverId") Long receiverId,
                              @Param("courseId") Long courseId,
                              @Param("limit") Integer limit);

    /**
     * 查询与当前用户相关的消息列表（作为发送者或接收者），用于按会话分组
     */
    List<Message> selectUserMessages(@Param("userId") Long userId,
                                     @Param("courseId") Long courseId,
                                     @Param("limit") Integer limit);

    /**
     * 查询某个会话（当前用户与对方用户，在指定课程下）的消息列表
     */
    List<Message> selectConversationMessages(@Param("userId") Long userId,
                                             @Param("otherUserId") Long otherUserId,
                                             @Param("courseId") Long courseId,
                                             @Param("offset") Integer offset,
                                             @Param("limit") Integer limit);

    /**
     * 将某个会话中“发给当前用户”的消息标记为已读
     */
    int markConversationRead(@Param("userId") Long userId,
                              @Param("otherUserId") Long otherUserId,
                              @Param("courseId") Long courseId);
}

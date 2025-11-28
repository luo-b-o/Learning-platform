package com.learning.platform.service;

import com.learning.platform.model.Message;

import java.util.List;

public interface MessageService {

    Message sendMessage(Message message);

    List<Message> getInbox(Long receiverId, Long courseId, Integer limit);

    /**
     * 获取与指定用户相关的所有消息（作为发送者或接收者），用于在上层按会话分组
     */
    List<Message> getUserMessages(Long userId, Long courseId, Integer limit);

    /**
     * 获取某个会话（当前用户与对方用户，在指定课程下）的消息列表
     */
    List<Message> getConversationMessages(Long userId, Long otherUserId, Long courseId, Integer page, Integer size);

    /**
     * 将某个会话中发给当前用户的消息标记为已读
     */
    void markConversationRead(Long userId, Long otherUserId, Long courseId);
}

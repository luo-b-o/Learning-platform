package com.learning.platform.service.impl;

import com.learning.platform.mapper.MessageMapper;
import com.learning.platform.model.Message;
import com.learning.platform.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public Message sendMessage(Message message) {
        message.setId(null);
        message.setIsRead(0);
        message.setCreateTime(new Date());
        messageMapper.insert(message);
        return message;
    }

    @Override
    public List<Message> getInbox(Long receiverId, Long courseId, Integer limit) {
        return messageMapper.selectInbox(receiverId, courseId, limit);
    }

    @Override
    public List<Message> getUserMessages(Long userId, Long courseId, Integer limit) {
        return messageMapper.selectUserMessages(userId, courseId, limit);
    }

    @Override
    public List<Message> getConversationMessages(Long userId, Long otherUserId, Long courseId, Integer page, Integer size) {
        if (page == null || page <= 0) {
            page = 1;
        }
        if (size == null || size <= 0) {
            size = 20;
        }
        int offset = (page - 1) * size;
        return messageMapper.selectConversationMessages(userId, otherUserId, courseId, offset, size);
    }

    @Override
    public void markConversationRead(Long userId, Long otherUserId, Long courseId) {
        messageMapper.markConversationRead(userId, otherUserId, courseId);
    }
}

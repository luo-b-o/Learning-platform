package com.learning.platform.model;

import lombok.Data;

import java.util.Date;

@Data
public class Message {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private Long courseId;
    private String content;
    private Integer isRead; // 0-未读, 1-已读
    private Date createTime;
}

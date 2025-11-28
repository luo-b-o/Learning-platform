package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class GroupMessage {
    private Long id;
    private Long groupId;
    private Long userId;
    private String content;
    private String fileUrl;
    private Integer type; // 0-文本, 1-图片, 2-文件
    private Date createTime;
} 
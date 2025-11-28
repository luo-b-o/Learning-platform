package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class Post {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type; // 0-博客, 1-讨论, 2-问答
    private Long courseId; // 课程讨论关联课程ID，非课程讨论为null
    private Long sectionId; // 章节讨论关联章节ID，非章节讨论为null
    private Long groupId; // 小组讨论关联小组ID，非小组讨论为null
    private Integer viewCount;
    private Integer commentCount;
    private Integer likeCount;
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-草稿, 1-已发布, 2-已删除
} 
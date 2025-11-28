package com.learning.platform.model;

import lombok.Data;

import java.util.Date;

@Data
public class PostDto {
    private Long id;
    private Long userId;
    private String authorName;
    private String title;
    private String content;
    private Integer type;
    private Long courseId;
    private Long sectionId;
    private Long groupId;
    private Integer viewCount;
    private Integer commentCount;
    private Integer likeCount;
    private Date createTime;
    private Date updateTime;
    private Integer status;
}

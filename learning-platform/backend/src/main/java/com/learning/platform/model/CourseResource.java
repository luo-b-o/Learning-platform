package com.learning.platform.model;

import lombok.Data;

import java.util.Date;

@Data
public class CourseResource {
    private Long id;
    private Long courseId;
    private Long chapterId;
    private Long sectionId;
    private String name;
    private String fileUrl;
    private String fileType;
    private Long size;
    private Long uploadUserId;
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-禁用/删除, 1-正常
}

package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class CourseGroup {
    private Long id;
    private Long courseId;
    private String name;
    private String description;
    private String notice;
    private Date createTime;
    private Date updateTime;
} 
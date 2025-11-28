package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class Assignment {
    private Long id;
    private Long courseId;
    private Long teacherId;
    private String title;
    private String content;
    private Date startTime;
    private Date endTime;
    private Date createTime;
    private Date updateTime;
} 
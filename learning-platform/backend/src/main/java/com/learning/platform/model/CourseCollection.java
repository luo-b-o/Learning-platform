package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class CourseCollection {
    private Long id;
    private Long userId;
    private Long courseId;
    private Date createTime;
} 
package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class Chapter {
    private Long id;
    private Long courseId;
    private String title;
    private Integer sort; // 排序
    private Date createTime;
    private Date updateTime;
} 
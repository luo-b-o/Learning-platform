package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class StudyProgress {
    private Long id;
    private Long userId;
    private Long courseId;
    private Long sectionId;
    private Integer progress; // 学习进度，百分比
    private Integer duration; // 学习时长(秒)
    private Date lastStudyTime;
    private Date createTime;
    private Date updateTime;
} 
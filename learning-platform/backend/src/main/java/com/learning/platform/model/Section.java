package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class Section {
    private Long id;
    private Long chapterId;
    private Long courseId;
    private String title;
    private String videoUrl;
    private Integer duration; // 时长(秒)
    private Integer sort; // 排序
    private String content; // 富文本内容
    private Date createTime;
    private Date updateTime;
} 
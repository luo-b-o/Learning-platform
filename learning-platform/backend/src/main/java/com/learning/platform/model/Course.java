package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class Course {
    private Long id;
    private String name;
    private String description;
    private String cover;
    private Long teacherId;
    private Integer status; // 0-未发布, 1-已发布, 2-已下架
    private Date createTime;
    private Date updateTime;
    private Integer categoryId;
    private Integer difficulty; // 1-初级, 2-中级, 3-高级
    private Integer enrollCount; // 报名人数
} 
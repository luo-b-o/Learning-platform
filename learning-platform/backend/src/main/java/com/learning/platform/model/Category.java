package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class Category {
    private Integer id;
    private String name;
    private Integer parentId;
    private String icon;
    private Integer sort;
    private Date createTime;
    private Date updateTime;
} 
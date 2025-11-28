package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String avatar;
    private UserRole role;
    private Date createTime;
    private Date updateTime;
    private Integer status; // 0-禁用, 1-正常
    
    public enum UserRole {
        STUDENT, TEACHER, ADMIN
    }
} 
package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class GroupMember {
    private Long id;
    private Long groupId;
    private Long userId;
    private Date joinTime;
} 
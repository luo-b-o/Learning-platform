package com.learning.platform.model;

import lombok.Data;
import java.util.Date;

@Data
public class AssignmentSubmission {
    private Long id;
    private Long assignmentId;
    private Long studentId;
    private String content;
    private String fileUrl;
    private Integer score;
    private String comment;
    private Date submitTime;
    private Date reviewTime;
    private Integer status; // 0-未提交, 1-已提交未批改, 2-已批改
} 
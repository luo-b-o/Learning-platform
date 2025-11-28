package com.learning.platform.model;

import lombok.Data;

import java.util.List;

/**
 * 课程大纲 DTO：包含课程基本信息 + 章节/小节树形结构
 */
@Data
public class CourseOutlineDto {
    private Long id;
    private String name;
    private String description;
    private String cover;

    private List<ChapterDto> chapters;
}

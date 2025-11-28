package com.learning.platform.model;

import lombok.Data;

import java.util.List;

/**
 * 章节 DTO：包含章节信息 + 该章节下的小节列表
 */
@Data
public class ChapterDto {
    private Long id;
    private Long courseId;
    private String title;
    private Integer sort;

    private List<Section> sections;
}

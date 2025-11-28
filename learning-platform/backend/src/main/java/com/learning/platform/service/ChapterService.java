package com.learning.platform.service;

import com.learning.platform.model.Chapter;

import java.util.List;

public interface ChapterService {

    Chapter getChapterById(Long id);

    List<Chapter> getChaptersByCourseId(Long courseId);

    Chapter createChapter(Chapter chapter);

    Chapter updateChapter(Chapter chapter);

    boolean deleteChapter(Long id);
}

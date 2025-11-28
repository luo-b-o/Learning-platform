package com.learning.platform.service.impl;

import com.learning.platform.mapper.ChapterMapper;
import com.learning.platform.model.Chapter;
import com.learning.platform.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ChapterServiceImpl implements ChapterService {

    @Autowired
    private ChapterMapper chapterMapper;

    @Override
    public Chapter getChapterById(Long id) {
        return chapterMapper.selectById(id);
    }

    @Override
    public List<Chapter> getChaptersByCourseId(Long courseId) {
        return chapterMapper.selectByCourseId(courseId);
    }

    @Override
    public Chapter createChapter(Chapter chapter) {
        Date now = new Date();
        chapter.setId(null);
        chapter.setCreateTime(now);
        chapter.setUpdateTime(now);
        chapterMapper.insert(chapter);
        return chapter;
    }

    @Override
    public Chapter updateChapter(Chapter chapter) {
        chapter.setUpdateTime(new Date());
        chapterMapper.update(chapter);
        return chapterMapper.selectById(chapter.getId());
    }

    @Override
    public boolean deleteChapter(Long id) {
        return chapterMapper.deleteById(id) > 0;
    }
}

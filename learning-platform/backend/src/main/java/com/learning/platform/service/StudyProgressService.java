package com.learning.platform.service;

import com.learning.platform.model.StudyProgress;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface StudyProgressService {

    void recordProgress(Long userId, Long courseId, Long sectionId, Integer progress, Integer duration);

    List<StudyProgress> getUserProgress(Long userId);

    List<StudyProgress> getUserCourseProgress(Long userId, Long courseId);

    /**
     * 获取进度概览和课程级别统计
     */
    Map<String, Object> getProgressOverview(Long userId);

    /**
     * 最近一段时间的学习时长（日粒度）
     */
    List<Map<String, Object>> getDailyStudyTime(Long userId, Date startDate);
}

package com.learning.platform.service.impl;

import com.learning.platform.mapper.CourseMapper;
import com.learning.platform.mapper.SectionMapper;
import com.learning.platform.mapper.StudyProgressMapper;
import com.learning.platform.model.Course;
import com.learning.platform.model.StudyProgress;
import com.learning.platform.service.StudyProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudyProgressServiceImpl implements StudyProgressService {

    @Autowired
    private StudyProgressMapper studyProgressMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private SectionMapper sectionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordProgress(Long userId, Long courseId, Long sectionId, Integer progress, Integer duration) {
        if (progress == null) {
            progress = 0;
        }
        if (duration == null) {
            duration = 0;
        }
        // 判断是否首次在该课程中产生学习记录，如果是则增加课程报名人数
        List<StudyProgress> existing = studyProgressMapper.selectByUserAndCourse(userId, courseId);
        boolean firstTimeForCourse = existing == null || existing.isEmpty();

        Date now = new Date();
        StudyProgress sp = new StudyProgress();
        sp.setUserId(userId);
        sp.setCourseId(courseId);
        sp.setSectionId(sectionId);
        sp.setProgress(progress);
        sp.setDuration(duration);
        sp.setLastStudyTime(now);
        sp.setCreateTime(now);
        sp.setUpdateTime(now);
        studyProgressMapper.upsertProgress(sp);

        if (firstTimeForCourse) {
            courseMapper.incrementEnrollCount(courseId);
        }
    }

    @Override
    public List<StudyProgress> getUserProgress(Long userId) {
        return studyProgressMapper.selectByUser(userId);
    }

    @Override
    public List<StudyProgress> getUserCourseProgress(Long userId, Long courseId) {
        return studyProgressMapper.selectByUserAndCourse(userId, courseId);
    }

    @Override
    public Map<String, Object> getProgressOverview(Long userId) {
        List<StudyProgress> list = studyProgressMapper.selectByUser(userId);
        Map<String, List<StudyProgress>> byCourse = list.stream()
                .collect(Collectors.groupingBy(sp -> String.valueOf(sp.getCourseId())));

        int enrolledCourses = byCourse.size();
        int completedCourses = 0;
        int totalDuration = 0;
        int completedSections = 0;

        // 统计已完成小节数量（进度 >= 100）
        completedSections = (int) list.stream()
                .filter(sp -> Optional.ofNullable(sp.getProgress()).orElse(0) >= 100)
                .count();

        // 课程级别统计
        List<Map<String, Object>> courseStats = new ArrayList<>();
        for (Map.Entry<String, List<StudyProgress>> entry : byCourse.entrySet()) {
            Long courseId = Long.valueOf(entry.getKey());
            List<StudyProgress> cps = entry.getValue();

            int courseDuration = cps.stream().mapToInt(sp -> Optional.ofNullable(sp.getDuration()).orElse(0)).sum();
            // 使用已完成小节数 / 总小节数 计算课程进度百分比
            int finishedSectionCount = (int) cps.stream()
                    .filter(sp -> Optional.ofNullable(sp.getProgress()).orElse(0) >= 100 && sp.getSectionId() != null)
                    .map(StudyProgress::getSectionId)
                    .distinct()
                    .count();
            int totalSections = sectionMapper.selectByCourseId(courseId).size();
            int courseProgress = totalSections == 0 ? 0 : (int) Math.round(finishedSectionCount * 100.0 / totalSections);
            // 最近一次学习时间和对应的小节ID
            StudyProgress lastRecord = cps.stream()
                    .filter(sp -> sp.getLastStudyTime() != null)
                    .max(Comparator.comparing(StudyProgress::getLastStudyTime))
                    .orElse(null);
            Date lastStudyTime = lastRecord != null ? lastRecord.getLastStudyTime() : null;
            Long lastSectionId = lastRecord != null ? lastRecord.getSectionId() : null;

            totalDuration += courseDuration;
            if (courseProgress >= 100) {
                completedCourses++;
            }

            Course course = courseMapper.selectById(courseId);
            Map<String, Object> c = new HashMap<>();
            c.put("courseId", courseId);
            c.put("courseName", course != null ? course.getName() : "课程" + courseId);
            // 这里暂时只返回 teacherId，前端如果需要老师姓名可以结合其它接口
            c.put("teacherName", course != null ? String.valueOf(course.getTeacherId()) : null);
            c.put("categoryName", ""); // 如需分类名可再查分类表
            c.put("cover", course != null ? course.getCover() : null);
            c.put("progress", courseProgress);
            c.put("duration", courseDuration);
            c.put("lastStudyTime", lastStudyTime);
            c.put("lastSectionId", lastSectionId);
            courseStats.add(c);
        }

        int completionRate = enrolledCourses == 0 ? 0 : (int) Math.round(completedCourses * 100.0 / enrolledCourses);

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> overview = new HashMap<>();
        overview.put("enrolledCourses", enrolledCourses);
        overview.put("completedCourses", completedCourses);
        overview.put("totalDuration", totalDuration);
        overview.put("completionRate", completionRate);
        overview.put("completedSections", completedSections);
        // averageScore 暂时没有成绩体系，先给 null
        overview.put("averageScore", null);

        result.put("overview", overview);
        result.put("courses", courseStats);
        return result;
    }

    @Override
    public List<Map<String, Object>> getDailyStudyTime(Long userId, Date startDate) {
        List<StudyProgressMapper.DailyStudyTime> list = studyProgressMapper.selectDailyStudyTime(userId, startDate);
        return list.stream().map(d -> {
            Map<String, Object> m = new HashMap<>();
            m.put("day", d.getDay());
            m.put("duration", d.getDuration());
            return m;
        }).collect(Collectors.toList());
    }
}

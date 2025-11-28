package com.learning.platform.controller;

import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.StudyProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/progress")
public class ProgressController {

    @Autowired
    private StudyProgressService studyProgressService;

    /**
     * 记录/更新学习进度
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> recordProgress(@AuthenticationPrincipal UserPrincipal currentUser,
                                            @RequestBody Map<String, Object> body) {
        Long courseId = body.get("courseId") == null ? null : Long.valueOf(body.get("courseId").toString());
        Long sectionId = body.get("sectionId") == null ? null : Long.valueOf(body.get("sectionId").toString());
        Integer progress = body.get("progress") == null ? 0 : Integer.valueOf(body.get("progress").toString());
        Integer duration = body.get("duration") == null ? 0 : Integer.valueOf(body.get("duration").toString());
        if (courseId == null || sectionId == null) {
            return ResponseEntity.badRequest().body("courseId 和 sectionId 不能为空");
        }
        studyProgressService.recordProgress(currentUser.getId(), courseId, sectionId, progress, duration);
        return ResponseEntity.ok().build();
    }

    /**
     * 当前学生的学习进度概览 + 课程列表
     */
    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getMyProgress(@AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> data = studyProgressService.getProgressOverview(currentUser.getId());

        // 最近7天学习时长
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -6);
        Date startDate = cal.getTime();
        List<Map<String, Object>> daily = studyProgressService.getDailyStudyTime(currentUser.getId(), startDate);
        data.put("dailyStudy", daily);
        return ResponseEntity.ok(data);
    }

    /**
     * 指定课程下的小节进度（可供学习页面使用）
     */
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getCourseProgress(@AuthenticationPrincipal UserPrincipal currentUser,
                                                                 @PathVariable("courseId") Long courseId) {
        List<com.learning.platform.model.StudyProgress> list =
                studyProgressService.getUserCourseProgress(currentUser.getId(), courseId);
        Map<String, Object> result = new HashMap<>();
        result.put("items", list);
        return ResponseEntity.ok(result);
    }
}

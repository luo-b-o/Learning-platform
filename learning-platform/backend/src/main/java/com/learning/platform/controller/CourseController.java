package com.learning.platform.controller;

import com.learning.platform.model.Course;
import com.learning.platform.model.CourseOutlineDto;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    /**
     * 获取当前教师的课程列表
     */
    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<List<Course>> getTeacherCourses(@AuthenticationPrincipal UserPrincipal currentUser) {
        Long teacherId = currentUser.getId();
        List<Course> list = courseService.getCoursesByTeacher(teacherId);
        return ResponseEntity.ok(list);
    }

    /**
     * 获取所有已发布课程（学生端/公开课程列表）
     */
    @GetMapping
    public ResponseEntity<List<Course>> listPublishedCourses() {
        List<Course> list = courseService.getPublishedCourses();
        return ResponseEntity.ok(list);
    }

    /**
     * 管理员获取所有课程（包含未发布/已下架）
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Course>> listAllCoursesForAdmin() {
        List<Course> list = courseService.getAllCoursesForAdmin();
        return ResponseEntity.ok(list);
    }

    /**
     * 创建课程
     */
    @PostMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<Course> createCourse(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @RequestBody Course course) {
        course.setTeacherId(currentUser.getId());
        Course created = courseService.createCourse(course);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新课程
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<Course> updateCourse(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @PathVariable("id") Long id,
                                               @RequestBody Course course) {
        course.setId(id);
        // 简化处理：不在这里强校验 teacherId，后续可根据需要补充
        Course updated = courseService.updateCourse(course);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteCourse(@AuthenticationPrincipal UserPrincipal currentUser,
                                          @PathVariable("id") Long id) {
        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean success = courseService.deleteCourse(id, currentUser.getId(), isAdmin);
        if (success) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().body("删除课程失败");
    }

    /**
     * 根据ID获取课程（学生/老师均可查看）
     */
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable("id") Long id) {
        Course course = courseService.getCourseById(id);
        if (course == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(course);
    }

    /**
     * 获取课程大纲（包含章节和小节），供学生端学习页使用
     */
    @GetMapping("/{id}/outline")
    public ResponseEntity<CourseOutlineDto> getCourseOutline(@PathVariable("id") Long id) {
        CourseOutlineDto outline = courseService.getCourseOutline(id);
        if (outline == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(outline);
    }
}

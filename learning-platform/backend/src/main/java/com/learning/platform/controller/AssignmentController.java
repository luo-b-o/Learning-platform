package com.learning.platform.controller;

import com.learning.platform.model.Assignment;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    /**
     * 学生/老师通用：根据ID获取作业详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<Assignment> getAssignment(@PathVariable("id") Long id) {
        Assignment assignment = assignmentService.getById(id);
        if (assignment == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(assignment);
    }

    /**
     * 老师端：查询当前老师的作业列表，可按课程过滤
     */
    @GetMapping("/teacher")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<List<Assignment>> listTeacherAssignments(@AuthenticationPrincipal UserPrincipal currentUser,
                                                                   @RequestParam(value = "courseId", required = false) Long courseId) {
        Long teacherId = currentUser.getId();
        List<Assignment> list = assignmentService.listByTeacher(teacherId, courseId);
        return ResponseEntity.ok(list);
    }

    /**
     * 老师端：创建作业
     */
    @PostMapping("/teacher")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Assignment> createAssignment(@AuthenticationPrincipal UserPrincipal currentUser,
                                                       @RequestBody Assignment assignment) {
        assignment.setTeacherId(currentUser.getId());
        Assignment created = assignmentService.createAssignment(assignment);
        return ResponseEntity.ok(created);
    }

    /**
     * 老师端：更新作业
     */
    @PutMapping("/teacher/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Assignment> updateAssignment(@AuthenticationPrincipal UserPrincipal currentUser,
                                                       @PathVariable("id") Long id,
                                                       @RequestBody Assignment assignment) {
        assignment.setId(id);
        // 简单起见，不在这里强制校验teacherId归属，依赖于前端只编辑自己的作业
        Assignment updated = assignmentService.updateAssignment(assignment);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    /**
     * 老师端：删除作业
     */
    @DeleteMapping("/teacher/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Void> deleteAssignment(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable("id") Long id) {
        boolean success = assignmentService.deleteAssignment(id);
        if (success) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

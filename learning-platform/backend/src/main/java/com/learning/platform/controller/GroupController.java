package com.learning.platform.controller;

import com.learning.platform.model.CourseGroup;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.CourseGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    private CourseGroupService courseGroupService;

    /**
     * 学生端：获取所有学习小组列表（暂不分页）
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<List<CourseGroup>> listGroups() {
        List<CourseGroup> list = courseGroupService.listAll();
        return ResponseEntity.ok(list);
    }

    /**
     * 根据ID获取小组详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<CourseGroup> getGroup(@PathVariable("id") Long id) {
        CourseGroup group = courseGroupService.getById(id);
        if (group == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(group);
    }

    /**
     * 创建学习小组：学生/老师/管理员均可创建
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public ResponseEntity<CourseGroup> createGroup(@AuthenticationPrincipal UserPrincipal currentUser,
                                                   @RequestBody CourseGroup group) {
        // 当前暂不强制绑定课程，可根据需要通过 courseId 做关联
        CourseGroup created = courseGroupService.createGroup(group);
        return ResponseEntity.ok(created);
    }
}

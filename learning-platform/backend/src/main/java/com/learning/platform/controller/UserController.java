package com.learning.platform.controller;

import com.learning.platform.model.User;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        User user = userService.getUserById(currentUser.getId());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@AuthenticationPrincipal UserPrincipal currentUser, @RequestBody User user) {
        // 确保只能更新自己的信息
        user.setId(currentUser.getId());
        if (userService.updateUser(user)) {
            return ResponseEntity.ok(new AuthController.ApiResponse(true, "用户信息更新成功"));
        } else {
            return ResponseEntity.badRequest().body(new AuthController.ApiResponse(false, "用户信息更新失败"));
        }
    }

    @PostMapping("/change-password")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserPrincipal currentUser, @RequestBody PasswordChangeRequest request) {
        if (userService.changePassword(currentUser.getId(), request.getOldPassword(), request.getNewPassword())) {
            return ResponseEntity.ok(new AuthController.ApiResponse(true, "密码修改成功"));
        } else {
            return ResponseEntity.badRequest().body(new AuthController.ApiResponse(false, "旧密码不正确"));
        }
    }

    // 内部类：密码修改请求
    public static class PasswordChangeRequest {
        private String oldPassword;
        private String newPassword;

        // getter和setter
        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
} 
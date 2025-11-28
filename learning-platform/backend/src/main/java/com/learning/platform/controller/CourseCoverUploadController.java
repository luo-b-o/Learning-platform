package com.learning.platform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.learning.platform.security.UserPrincipal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class CourseCoverUploadController {

    private static final String COVER_UPLOAD_DIR = "uploads/course-covers";

    @PostMapping("/course-cover")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadCourseCover(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("文件不能为空");
        }

        // 确保上传目录存在
        Path uploadPath = Paths.get(COVER_UPLOAD_DIR).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            ext = originalFilename.substring(dotIndex);
        }
        String storedFileName = UUID.randomUUID() + ext;
        Path targetLocation = uploadPath.resolve(storedFileName);
        file.transferTo(targetLocation.toFile());

        // 生成可访问的相对 URL（由 WebMvcConfig /uploads/** 静态资源映射）
        String fileUrl = "/" + COVER_UPLOAD_DIR + "/" + storedFileName;

        Map<String, Object> result = new HashMap<>();
        result.put("url", fileUrl);
        return ResponseEntity.ok(result);
    }
}

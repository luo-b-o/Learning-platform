package com.learning.platform.controller;

import com.learning.platform.model.CourseResource;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.CourseResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/resources")
public class CourseResourceController {

    private static final String UPLOAD_DIR = "uploads/resources";

    @Autowired
    private CourseResourceService courseResourceService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadResource(@AuthenticationPrincipal UserPrincipal currentUser,
                                            @RequestParam("file") MultipartFile file,
                                            @RequestParam("courseId") Long courseId,
                                            @RequestParam(value = "chapterId", required = false) Long chapterId,
                                            @RequestParam(value = "sectionId", required = false) Long sectionId,
                                            @RequestParam(value = "name", required = false) String name) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("文件不能为空");
        }

        // 确保上传目录存在
        Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int dotIndex = originalFilename.lastIndexOf('.')
;        if (dotIndex >= 0) {
            ext = originalFilename.substring(dotIndex);
        }
        String storedFileName = UUID.randomUUID() + ext;
        Path targetLocation = uploadPath.resolve(storedFileName);
        file.transferTo(targetLocation.toFile());

        String displayName = (name == null || name.isEmpty()) ? originalFilename : name;
        String fileType = file.getContentType();
        Long size = file.getSize();

        // 简单使用相对路径作为访问 URL，后续可替换为静态资源或对象存储地址
        String fileUrl = "/" + UPLOAD_DIR + "/" + storedFileName;

        CourseResource resource = courseResourceService.uploadResource(
                courseId,
                chapterId,
                sectionId,
                displayName,
                fileUrl,
                fileType,
                size,
                currentUser.getId()
        );

        return ResponseEntity.ok(resource);
    }

    @GetMapping
    public ResponseEntity<List<CourseResource>> listResources(@RequestParam("courseId") Long courseId,
                                                              @RequestParam(value = "chapterId", required = false) Long chapterId,
                                                              @RequestParam(value = "sectionId", required = false) Long sectionId) {
        List<CourseResource> list = courseResourceService.listResources(courseId, chapterId, sectionId);
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteResource(@AuthenticationPrincipal UserPrincipal currentUser,
                                            @PathVariable("id") Long id) {
        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean success = courseResourceService.deleteResource(id, currentUser.getId(), isAdmin);
        if (success) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().body("删除资源失败");
        }
    }
}

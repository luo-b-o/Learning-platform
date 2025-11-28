package com.learning.platform.controller;

import com.learning.platform.model.Chapter;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chapters")
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @GetMapping("/{id}")
    public ResponseEntity<Chapter> getChapter(@PathVariable("id") Long id) {
        Chapter chapter = chapterService.getChapterById(id);
        if (chapter == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(chapter);
    }

    @GetMapping
    public ResponseEntity<List<Chapter>> getChaptersByCourse(@RequestParam("courseId") Long courseId) {
        return ResponseEntity.ok(chapterService.getChaptersByCourseId(courseId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Chapter> createChapter(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @RequestBody Chapter chapter) {
        if (chapter.getCourseId() == null) {
            return ResponseEntity.badRequest().build();
        }
        Chapter created = chapterService.createChapter(chapter);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Chapter> updateChapter(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable("id") Long id,
                                                 @RequestBody Chapter chapter) {
        chapter.setId(id);
        Chapter updated = chapterService.updateChapter(chapter);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Void> deleteChapter(@AuthenticationPrincipal UserPrincipal currentUser,
                                              @PathVariable("id") Long id) {
        boolean success = chapterService.deleteChapter(id);
        if (success) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

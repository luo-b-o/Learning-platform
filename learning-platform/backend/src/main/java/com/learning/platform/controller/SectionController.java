package com.learning.platform.controller;

import com.learning.platform.model.Section;
import com.learning.platform.security.UserPrincipal;
import com.learning.platform.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sections")
public class SectionController {

    @Autowired
    private SectionService sectionService;

    @GetMapping("/{id}")
    public ResponseEntity<Section> getSection(@PathVariable("id") Long id) {
        Section section = sectionService.getSectionById(id);
        if (section == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(section);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Section> createSection(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @RequestBody Section section) {
        if (section.getChapterId() == null) {
            return ResponseEntity.badRequest().build();
        }
        Section created = sectionService.createSection(section);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Section> updateSection(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable("id") Long id,
                                                 @RequestBody Section section) {
        section.setId(id);
        Section updated = sectionService.updateSection(section);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<Void> deleteSection(@AuthenticationPrincipal UserPrincipal currentUser,
                                              @PathVariable("id") Long id) {
        boolean success = sectionService.deleteSection(id);
        if (success) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

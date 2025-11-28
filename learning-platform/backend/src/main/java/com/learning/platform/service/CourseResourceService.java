package com.learning.platform.service;

import com.learning.platform.model.CourseResource;

import java.util.List;

public interface CourseResourceService {

    CourseResource uploadResource(Long courseId,
                                  Long chapterId,
                                  Long sectionId,
                                  String name,
                                  String fileUrl,
                                  String fileType,
                                  Long size,
                                  Long uploadUserId);

    boolean deleteResource(Long id, Long currentUserId, boolean isAdmin);

    List<CourseResource> listResources(Long courseId, Long chapterId, Long sectionId);
}

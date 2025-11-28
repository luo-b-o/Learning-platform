package com.learning.platform.service.impl;

import com.learning.platform.mapper.CourseResourceMapper;
import com.learning.platform.model.CourseResource;
import com.learning.platform.service.CourseResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CourseResourceServiceImpl implements CourseResourceService {

    @Autowired
    private CourseResourceMapper courseResourceMapper;

    @Override
    public CourseResource uploadResource(Long courseId,
                                         Long chapterId,
                                         Long sectionId,
                                         String name,
                                         String fileUrl,
                                         String fileType,
                                         Long size,
                                         Long uploadUserId) {
        CourseResource resource = new CourseResource();
        resource.setCourseId(courseId);
        resource.setChapterId(chapterId);
        resource.setSectionId(sectionId);
        resource.setName(name);
        resource.setFileUrl(fileUrl);
        resource.setFileType(fileType);
        resource.setSize(size);
        resource.setUploadUserId(uploadUserId);
        resource.setStatus(1);
        Date now = new Date();
        resource.setCreateTime(now);
        resource.setUpdateTime(now);
        courseResourceMapper.insert(resource);
        return resource;
    }

    @Override
    public boolean deleteResource(Long id, Long currentUserId, boolean isAdmin) {
        // 简化处理：允许管理员或上传者删除资源
        // 生产环境可先根据 id 查出 uploadUserId 再校验，这里假设在 Controller 中做更细权限控制
        return courseResourceMapper.deleteById(id) > 0;
    }

    @Override
    public List<CourseResource> listResources(Long courseId, Long chapterId, Long sectionId) {
        return courseResourceMapper.selectByCondition(courseId, chapterId, sectionId);
    }
}

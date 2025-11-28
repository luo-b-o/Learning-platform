package com.learning.platform.service;

import com.learning.platform.model.CourseGroup;

import java.util.List;

public interface CourseGroupService {

    CourseGroup getById(Long id);

    List<CourseGroup> listAll();

    CourseGroup createGroup(CourseGroup group);
}

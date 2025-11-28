package com.learning.platform.service;

import com.learning.platform.model.Assignment;

import java.util.List;

public interface AssignmentService {

    Assignment getById(Long id);

    List<Assignment> listByTeacher(Long teacherId, Long courseId);

    Assignment createAssignment(Assignment assignment);

    Assignment updateAssignment(Assignment assignment);

    boolean deleteAssignment(Long id);
}

package com.learning.platform.service.impl;

import com.learning.platform.mapper.AssignmentMapper;
import com.learning.platform.model.Assignment;
import com.learning.platform.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AssignmentServiceImpl implements AssignmentService {

    @Autowired
    private AssignmentMapper assignmentMapper;

    @Override
    public Assignment getById(Long id) {
        return assignmentMapper.selectById(id);
    }

    @Override
    public List<Assignment> listByTeacher(Long teacherId, Long courseId) {
        return assignmentMapper.selectByTeacher(teacherId, courseId);
    }

    @Override
    public Assignment createAssignment(Assignment assignment) {
        Date now = new Date();
        assignment.setId(null);
        assignment.setCreateTime(now);
        assignment.setUpdateTime(now);
        assignmentMapper.insert(assignment);
        return assignment;
    }

    @Override
    public Assignment updateAssignment(Assignment assignment) {
        assignment.setUpdateTime(new Date());
        assignmentMapper.update(assignment);
        return assignmentMapper.selectById(assignment.getId());
    }

    @Override
    public boolean deleteAssignment(Long id) {
        return assignmentMapper.deleteById(id) > 0;
    }
}

package com.learning.platform.service.impl;

import com.learning.platform.mapper.CourseGroupMapper;
import com.learning.platform.model.CourseGroup;
import com.learning.platform.service.CourseGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CourseGroupServiceImpl implements CourseGroupService {

    @Autowired
    private CourseGroupMapper courseGroupMapper;

    @Override
    public CourseGroup getById(Long id) {
        return courseGroupMapper.selectById(id);
    }

    @Override
    public List<CourseGroup> listAll() {
        return courseGroupMapper.selectAll();
    }

    @Override
    public CourseGroup createGroup(CourseGroup group) {
        Date now = new Date();
        group.setId(null);
        group.setCreateTime(now);
        group.setUpdateTime(now);
        courseGroupMapper.insert(group);
        return group;
    }
}

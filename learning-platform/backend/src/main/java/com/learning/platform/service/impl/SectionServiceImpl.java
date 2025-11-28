package com.learning.platform.service.impl;

import com.learning.platform.mapper.SectionMapper;
import com.learning.platform.model.Section;
import com.learning.platform.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class SectionServiceImpl implements SectionService {

    @Autowired
    private SectionMapper sectionMapper;

    @Override
    public Section getSectionById(Long id) {
        return sectionMapper.selectById(id);
    }

    @Override
    public Section createSection(Section section) {
        Date now = new Date();
        section.setId(null);
        section.setCreateTime(now);
        section.setUpdateTime(now);
        sectionMapper.insert(section);
        return section;
    }

    @Override
    public Section updateSection(Section section) {
        section.setUpdateTime(new Date());
        sectionMapper.update(section);
        return sectionMapper.selectById(section.getId());
    }

    @Override
    public boolean deleteSection(Long id) {
        return sectionMapper.deleteById(id) > 0;
    }
}

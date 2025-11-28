package com.learning.platform.service;

import com.learning.platform.model.Section;

public interface SectionService {

    Section getSectionById(Long id);

    Section createSection(Section section);

    Section updateSection(Section section);

    boolean deleteSection(Long id);
}

package com.learning.platform.service.impl;

import com.learning.platform.mapper.ChapterMapper;
import com.learning.platform.mapper.CourseMapper;
import com.learning.platform.mapper.CourseResourceMapper;
import com.learning.platform.mapper.SectionMapper;
import com.learning.platform.model.Chapter;
import com.learning.platform.model.ChapterDto;
import com.learning.platform.model.Course;
import com.learning.platform.model.CourseOutlineDto;
import com.learning.platform.model.Section;
import com.learning.platform.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private SectionMapper sectionMapper;

    @Autowired
    private CourseResourceMapper courseResourceMapper;

    @Override
    public Course createCourse(Course course) {
        Date now = new Date();
        course.setCreateTime(now);
        course.setUpdateTime(now);
        if (course.getStatus() == null) {
            course.setStatus(0); // 默认未发布
        }
        if (course.getEnrollCount() == null) {
            course.setEnrollCount(0);
        }
        if (course.getDifficulty() == null) {
            course.setDifficulty(1);
        }
        courseMapper.insert(course);
        return course;
    }

    @Override
    public Course updateCourse(Course course) {
        course.setUpdateTime(new Date());
        courseMapper.update(course);
        return courseMapper.selectById(course.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCourse(Long id, Long teacherId, boolean isAdmin) {
        // 这里可以加上教师权限校验，当前先简单允许教师删除自己的课程或管理员删除
        // 更严格的校验可以在 Controller 中根据当前登录用户和课程的 teacherId 来判断

        // 先删除课程相关的资源，避免外键约束错误
        courseResourceMapper.deleteByCourseId(id);

        // 再删除课程本身
        return courseMapper.deleteById(id) > 0;
    }

    @Override
    public Course getCourseById(Long id) {
        return courseMapper.selectById(id);
    }

    @Override
    public List<Course> getCoursesByTeacher(Long teacherId) {
        return courseMapper.selectByTeacherId(teacherId);
    }

    @Override
    public List<Course> getPublishedCourses() {
        // 只返回已发布的课程，供学生端/公开课程列表使用
        return courseMapper.selectPublishedCourses();
    }

    @Override
    public List<Course> getAllCoursesForAdmin() {
        // 管理员查看所有课程（包含未发布/已下架）
        return courseMapper.selectAllCourses();
    }

    @Override
    public CourseOutlineDto getCourseOutline(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return null;
        }

        // 查询该课程下的所有章节和小节
        List<Chapter> chapters = chapterMapper.selectByCourseId(courseId);
        List<Section> sections = sectionMapper.selectByCourseId(courseId);

        // 按 chapterId 分组小节
        Map<Long, List<Section>> sectionMap = sections.stream()
                .collect(Collectors.groupingBy(Section::getChapterId));

        List<ChapterDto> chapterDtos = new ArrayList<>();
        for (Chapter chapter : chapters) {
            ChapterDto dto = new ChapterDto();
            dto.setId(chapter.getId());
            dto.setCourseId(chapter.getCourseId());
            dto.setTitle(chapter.getTitle());
            dto.setSort(chapter.getSort());
            List<Section> sectionList = sectionMap.getOrDefault(chapter.getId(), new ArrayList<>());
            dto.setSections(sectionList);
            chapterDtos.add(dto);
        }

        CourseOutlineDto outline = new CourseOutlineDto();
        outline.setId(course.getId());
        outline.setName(course.getName());
        outline.setDescription(course.getDescription());
        outline.setCover(course.getCover());
        outline.setChapters(chapterDtos);
        return outline;
    }
}

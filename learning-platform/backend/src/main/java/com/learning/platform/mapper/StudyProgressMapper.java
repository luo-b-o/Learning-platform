package com.learning.platform.mapper;

import com.learning.platform.model.StudyProgress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface StudyProgressMapper {

    int upsertProgress(StudyProgress progress);

    StudyProgress selectByUserAndSection(@Param("userId") Long userId,
                                         @Param("sectionId") Long sectionId);

    List<StudyProgress> selectByUser(@Param("userId") Long userId);

    List<StudyProgress> selectByUserAndCourse(@Param("userId") Long userId,
                                              @Param("courseId") Long courseId);

    /** 最近若干天的学习时长统计 */
    List<DailyStudyTime> selectDailyStudyTime(@Param("userId") Long userId,
                                              @Param("startDate") Date startDate);

    class DailyStudyTime {
        private Date day;
        private Integer duration;

        public Date getDay() {
            return day;
        }

        public void setDay(Date day) {
            this.day = day;
        }

        public Integer getDuration() {
            return duration;
        }

        public void setDuration(Integer duration) {
            this.duration = duration;
        }
    }
}

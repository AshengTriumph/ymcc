package cn.cgs.ymcc.vo;

import cn.cgs.ymcc.domain.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseDetailDataVo {
    //课程信息
    private Course course;
    //课程收费信息
    private CourseMarket courseMarket;
    //课程对应的章节
    private List<CourseChapter> courseChapters;
    // 课程讲师
    private List<Teacher> teachers;

    // 课程详情
    private CourseDetail courseDetail;

    // 课程摘要
    private CourseSummary courseSummary;

}

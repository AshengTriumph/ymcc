package cn.cgs.ymcc.dto;

import cn.cgs.ymcc.domain.Course;
import cn.cgs.ymcc.domain.CourseDetail;
import cn.cgs.ymcc.domain.CourseMarket;
import cn.cgs.ymcc.domain.CourseResource;
import lombok.Data;

import java.util.List;

@Data
public class CourseSaveDto {
    private Course course;
    private CourseDetail courseDetail;
    private CourseMarket courseMarket;
    private CourseResource courseResource;
    private List<Long> teacherIds;
}

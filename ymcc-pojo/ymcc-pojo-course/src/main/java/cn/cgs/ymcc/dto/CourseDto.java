package cn.cgs.ymcc.dto;

import cn.cgs.ymcc.domain.Course;
import cn.cgs.ymcc.domain.CourseMarket;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseDto {
    private Course course;
    private CourseMarket courseMarket;
}

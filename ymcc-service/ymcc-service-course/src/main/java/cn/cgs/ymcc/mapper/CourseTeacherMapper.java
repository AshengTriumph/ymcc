package cn.cgs.ymcc.mapper;

import cn.cgs.ymcc.domain.CourseTeacher;
import cn.cgs.ymcc.domain.Teacher;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 课程和老师的中间表 Mapper 接口
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
public interface CourseTeacherMapper extends BaseMapper<CourseTeacher> {

    /**
     * 根据课程id查询老师信息
     * @param courseId
     * @return
     */
    List<Teacher> selectTeacherByCourseId(Long courseId);
}

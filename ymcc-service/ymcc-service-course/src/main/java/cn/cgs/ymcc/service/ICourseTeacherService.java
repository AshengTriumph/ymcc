package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.CourseTeacher;
import cn.cgs.ymcc.domain.Teacher;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 课程和老师的中间表 服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
public interface ICourseTeacherService extends IService<CourseTeacher> {


    /**
     * 根据课程id查询老师
     * @param courseId
     * @return
     */
    List<Teacher> selectTeacherByCourseId(Long courseId);
}

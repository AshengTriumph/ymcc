package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.CourseTeacher;
import cn.cgs.ymcc.domain.Teacher;
import cn.cgs.ymcc.mapper.CourseTeacherMapper;
import cn.cgs.ymcc.service.ICourseTeacherService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 课程和老师的中间表 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
@Service
public class CourseTeacherServiceImpl extends ServiceImpl<CourseTeacherMapper, CourseTeacher> implements ICourseTeacherService {
    @Autowired
    private CourseTeacherMapper courseTeacherMapper;

    @Override
    public List<Teacher> selectTeacherByCourseId(Long courseId) {
        return courseTeacherMapper.selectTeacherByCourseId(courseId);
    }
}

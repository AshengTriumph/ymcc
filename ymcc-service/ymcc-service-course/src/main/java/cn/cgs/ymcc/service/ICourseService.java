package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.Course;
import cn.cgs.ymcc.dto.CourseInfoDto;
import cn.cgs.ymcc.dto.CourseSaveDto;
import cn.cgs.ymcc.vo.CourseDetailDataVo;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
public interface ICourseService extends IService<Course> {

    /**
     *新增课程
     * @param courseSaveDto
     */
    void save(CourseSaveDto courseSaveDto);

    /**
     * 上线课程
     * @param courseIds
     */
    void onLineCourse(List<Long> courseIds);

    /**
     *根据课程id,查询课程信息 订单相关
     * @param courseId
     * @return
     */
    CourseInfoDto info(String courseId);

    /**
     * 根据课程id,查询课程详情
     * @param courseId
     * @return
     */
    CourseDetailDataVo detail(Long courseId);
}

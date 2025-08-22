package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.CourseChapter;
import cn.cgs.ymcc.mapper.CourseChapterMapper;
import cn.cgs.ymcc.service.ICourseChapterService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 课程章节 ， 一个课程，多个章节，一个章节，多个视频 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
@Service
public class CourseChapterServiceImpl extends ServiceImpl<CourseChapterMapper, CourseChapter> implements ICourseChapterService {

    @Override
    public List<CourseChapter> listByCourseId(Long courseId) {
        Wrapper<CourseChapter> ww = new EntityWrapper<CourseChapter>();
        ww.eq("course_id",courseId);
        List<CourseChapter> courseChapters = selectList(ww);
        return courseChapters;
    }
}

package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.KillCourse;
import cn.cgs.ymcc.dto.KillDto;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-26
 */
public interface IKillCourseService extends IService<KillCourse> {

    /**
     * 添加秒杀课程
     * @param killCourse
     */
    void save(KillCourse killCourse);

    /**
     * 查询所有正在秒杀的课程
     * @return
     */
    List<KillCourse> queryOnlineAll();

    /**
     * 查询一个正在秒杀的课程，从Redis中查获取
     * @param activityId
     * @param courseId
     * @return
     */
    KillCourse queryOnlineOne(Long activityId, Long courseId);

    /**
     * 秒杀
     * @param killDto
     * @return
     */
    String kill(KillDto killDto);
}

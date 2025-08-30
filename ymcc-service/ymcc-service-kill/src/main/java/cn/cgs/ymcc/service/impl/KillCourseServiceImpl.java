package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.KillActivity;
import cn.cgs.ymcc.domain.KillCourse;
import cn.cgs.ymcc.dto.KillDto;
import cn.cgs.ymcc.dto.RedisOrderDto;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.KillCourseMapper;
import cn.cgs.ymcc.service.IKillActivityService;
import cn.cgs.ymcc.service.IKillCourseService;
import cn.cgs.ymcc.util.CodeGenerateUtils;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-26
 */
@Service
public class KillCourseServiceImpl extends ServiceImpl<KillCourseMapper, KillCourse> implements IKillCourseService {
    @Autowired
    private IKillActivityService killActivityService;

    @Autowired
    private RedisTemplate<Object,Object> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public void save(KillCourse killCourse) {
        //1.校验 略----
        KillActivity killActivity1 = killActivityService.selectById(killCourse.getActivityId());
        if (Objects.equals(killActivity1.getPublishStatus(), KillActivity.PUBLISH_STATUS_SUCCESS)){
            throw new GlobalException("该活动已经发布,不能再继续添加课程");
        }


        //2.添加课程

        //判断该课程是否已经加入该活动的秒杀了
        //根据活动id和课程id查询 t_kill_course
        Wrapper<KillCourse> ww = new EntityWrapper<>();
        ww.eq("activity_id",killCourse.getActivityId());
        ww.eq("course_id",killCourse.getCourseId());
        KillCourse killCourseFromDB = selectOne(ww);
        if (killCourseFromDB != null){
            throw new GlobalException("该课程已经加入该活动的秒杀");
        }

        KillActivity killActivity = killActivityService.selectById(killCourse.getActivityId());


        killCourse.setKillLimit(1);
        killCourse.setKillSort(0);
        killCourse.setPublishStatus(KillCourse.PUBLISH_STATUS_WAIT);
        killCourse.setStartTime(killActivity.getBeginTime());
        killCourse.setEndTime(killActivity.getEndTime());
        killCourse.setCreateTime(new Date());
        killCourse.setTimeStr(killActivity.getTimeStr());

        insert(killCourse);
    }

    @Override
    public List<KillCourse> queryOnlineAll() {
        Set<Object> keys = redisTemplate.keys("activity:*");
        List<KillCourse> killCourses =new ArrayList<>();
        if (keys == null|| keys.size()==0){
            return killCourses ;
        }

        for (Object key : keys) {
            List values = redisTemplate.opsForHash().values(key);

            killCourses.addAll(values);
        }
        return killCourses;
    }

    @Override
    public KillCourse queryOnlineOne(Long activityId, Long courseId) {
        Object o = redisTemplate.opsForHash().get("activity:" + activityId, "course:" + courseId);
        if (o != null){
            return (KillCourse) o;
        }else {
            throw new GlobalException("该课程不存在");
        }
    }

    @Override
    public String kill(KillDto killDto) {
        //1.校验 非空
        Long loginId = 3L ;
        //2.判断数据（课程）是否存在
        Object o = redisTemplate.opsForHash().get("activity:" + killDto.getActivityId(), "course:" + killDto.getCourseId());
        if (o == null){
            throw new GlobalException("该课程不存在");
        }
        //3.判断活动是否开始,当前时间是否大于活动结束 时间
        KillCourse killCourse = (KillCourse) o;
        Date now = new Date();
        if (now.getTime()>killCourse.getEndTime()){
            throw new GlobalException("该课程秒杀活动已经结束");
        }
        //4.减库存
        RSemaphore semaphore = redissonClient.getSemaphore("activity:"+killDto.getActivityId()+":"+"course:"+killDto.getCourseId());
        //默认尝试获取1个信号量,-1
        boolean tryAcquire = semaphore.tryAcquire(1);
        if (!tryAcquire){
            throw new GlobalException("该课程已经秒杀完毕,请关注下次秒杀活动!!!");
        }

        //5.创建临时订单
        RedisOrderDto redisOrderDto = new RedisOrderDto();
        redisOrderDto.setOrderNo(CodeGenerateUtils.generateOrderSn(loginId));
        redisOrderDto.setTotalAmount(killCourse.getKillPrice());
        redisOrderDto.setLoginId(loginId);
        redisOrderDto.setCourseName(killCourse.getCourseName());
        redisOrderDto.setCourseId(killCourse.getCourseId());
        redisOrderDto.setCoursePic(killCourse.getCoursePic());

        //6.保存临时订单，存入redis中
        redisTemplate.opsForValue().set("redisOrder:"+redisOrderDto.getOrderNo(),redisOrderDto);

        return redisOrderDto.getOrderNo();
    }
}

package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.KillActivity;
import cn.cgs.ymcc.domain.KillCourse;
import cn.cgs.ymcc.dto.KillActivityDto;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.KillActivityMapper;
import cn.cgs.ymcc.service.IKillActivityService;
import cn.cgs.ymcc.service.IKillCourseService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicReference;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-26
 */
@Service
@Slf4j
public class KillActivityServiceImpl extends ServiceImpl<KillActivityMapper, KillActivity> implements IKillActivityService {

    @Autowired
    private IKillCourseService killCourseService;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;
    @Override
    public void save(KillActivityDto killActivitydto) {
        KillActivity killActivity = new KillActivity();
        killActivity.setName(killActivitydto.getName());
        killActivity.setBeginTime(killActivitydto.getBeginTime().getTime());
        killActivity.setEndTime(killActivitydto.getEndTime().getTime());
        killActivity.setPublishStatus(KillActivity.PUBLISH_STATUS_WAIT);
        killActivity.setCreateTime(new Date());
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String str = simpleDateFormat.format(killActivitydto.getBeginTime());
        killActivity.setTimeStr(str);
        insert(killActivity);


    }

    @Override
    public void publish(Long id) {
        //1.校验
        //3.修改秒杀活动关联课程状态
        Wrapper<KillCourse> ww = new EntityWrapper<>();
        ww.eq("activity_id",id);
        List<KillCourse> killCourses = killCourseService.selectList(ww);

        if (killCourses == null|| killCourses.size()==0){
            throw new GlobalException("该秒杀活动没有关联课程");
        }

        KillActivity killActivity = selectById(id);
        //如果秒杀活动已发布，直接提示该活动已发布
        if (Objects.equals(killActivity.getPublishStatus(), KillActivity.PUBLISH_STATUS_SUCCESS)){
            throw new RuntimeException("该秒杀活动已发布");
        }

        //2.修改秒杀活动状态
        killActivity.setPublishStatus(KillActivity.PUBLISH_STATUS_SUCCESS);
        killActivity.setPublishTime(new Date());
        updateById(killActivity);


        for (KillCourse killCourse : killCourses) {


            //hash中的大key： 课程信息
            String key ="activity:"+id ;
            //库存数量  @TODO:信号量
            //redisTemplate.opsForValue().set("course:"+killCourse.getCourseId(),killCourse.getKillCount());
            RSemaphore semaphore = redissonClient.getSemaphore(key+":"+"course:"+killCourse.getCourseId());
            boolean setPermits = semaphore.trySetPermits(killCourse.getKillCount());
            if (setPermits){
                killCourse.setPublishStatus(KillCourse.PUBLISH_STATUS_SUCCESS);
                killCourse.setPublishTime(new Date());
                killCourseService.updateById(killCourse);

                //4.缓存预热：存入Redis

                redisTemplate.opsForHash().put(key,"course:"+killCourse.getCourseId(),killCourse);
            }else {
                log.error("秒杀活动：{},添加秒杀课程失败:{}",killActivity,killCourse);
            }


        }

    }
}

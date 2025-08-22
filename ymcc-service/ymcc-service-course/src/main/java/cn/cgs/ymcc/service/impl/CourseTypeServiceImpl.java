package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.CourseType;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.CourseTypeMapper;
import cn.cgs.ymcc.service.ICourseTypeService;
import cn.cgs.ymcc.vo.CourseTypeCrumbsVo;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 课程目录 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
@Slf4j
@Service
public class CourseTypeServiceImpl extends ServiceImpl<CourseTypeMapper, CourseType> implements ICourseTypeService {

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Override
    public List<CourseType> treeData() {
        //从Redis中获取课程数据
        //如果存在则从Redis中获取，直接返回
        Object o = redisTemplate.opsForValue().get(BusinessConstants.REDIS_COURSE_TYPE_TREE_DATA);
        if (o != null) {
            log.info("从Redis中获取课程数据：{}", o);
            return (List<CourseType>) o;
        }
        //不存在Redis中，则从MySQL中获取，添加到Redis中
        //从MySQL中获取课程数据
        List<CourseType> firstLevelCourseTypeList = getCourseTypes();
        log.info("从MySQL中获取课程数据：{}", firstLevelCourseTypeList);
        //存入Redis中
        redisTemplate.opsForValue().set(BusinessConstants.REDIS_COURSE_TYPE_TREE_DATA, firstLevelCourseTypeList);


        return firstLevelCourseTypeList;
    }

    @Override
    public List<CourseTypeCrumbsVo> crumbs(Long courseTypeId) {
        // 判断参数
        if(courseTypeId==null){
            throw new GlobalException("参数异常");

        }

        // 根据id查询
        CourseType courseType = selectById(courseTypeId);

        if(courseType==null){
            throw new GlobalException("参数异常");
        }

        // 获取path，
        String[] idStrs = courseType.getPath().split("\\.");

        List<CourseType> courseTypes = selectBatchIds(Arrays.asList(idStrs));

        List<CourseTypeCrumbsVo> courseTypeCrumbsVos = new ArrayList<>();

        courseTypes.forEach(type -> {
            EntityWrapper<CourseType> wrapper = new EntityWrapper<>();

            wrapper.eq("pid",type.getPid());
            wrapper.notIn("id",type.getId());
            List<CourseType> others = selectList(wrapper);

            courseTypeCrumbsVos.add(new CourseTypeCrumbsVo(type,others));
        });

        return courseTypeCrumbsVos;
    }

    private List<CourseType> getCourseTypes() {
        //获取所有课程数据
        List<CourseType> allCourseTypeList =selectList(null);

        HashMap<Long, CourseType> allCourseTypeMap = new HashMap<>();
        for (CourseType courseType : allCourseTypeList) {
            allCourseTypeMap.put(courseType.getId(), courseType);
        }

        //第一层课程 目录
        List<CourseType> firstLevelCourseTypeList = new ArrayList<>();
        for (CourseType courseType : allCourseTypeList) {
            if(courseType.getPid()==0||courseType.getPid()==null){
                firstLevelCourseTypeList.add(courseType);
            }else {
                CourseType parentCourseType = allCourseTypeMap.get(courseType.getPid());
                if (parentCourseType != null){
                    parentCourseType.getChildren().add(courseType);
                }
            }
        }
        return firstLevelCourseTypeList;
    }

    @Override
    public boolean insert(CourseType entity) {
        //MySQL数据发生改变，则删除Redis中课程数据
        redisTemplate.delete(BusinessConstants.REDIS_COURSE_TYPE_TREE_DATA);
        return super.insert(entity);
    }

    @Override
    public boolean deleteById(Serializable id) {
        //MySQL数据发生改变，则删除Redis中课程数据
        redisTemplate.delete(BusinessConstants.REDIS_COURSE_TYPE_TREE_DATA);
        return super.deleteById(id);
    }

    @Override
    public boolean updateById(CourseType entity) {
        //MySQL数据发生改变，则删除Redis中课程数据
        redisTemplate.delete(BusinessConstants.REDIS_COURSE_TYPE_TREE_DATA);
        return super.updateById(entity);
    }
}

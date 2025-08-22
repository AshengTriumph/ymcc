package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.CourseType;
import cn.cgs.ymcc.vo.CourseTypeCrumbsVo;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 课程目录 服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
public interface ICourseTypeService extends IService<CourseType> {

    /**
     * 获取课程目录树结构
     * 无限级树
     * @return
     */
    List<CourseType> treeData();

    /**
     * 获取课程目录面包屑
     * @param courseTypeId
     * @return
     */
    List<CourseTypeCrumbsVo> crumbs(Long courseTypeId);
}

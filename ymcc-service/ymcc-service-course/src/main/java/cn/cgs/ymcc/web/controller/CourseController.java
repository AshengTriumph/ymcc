package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.dto.CourseInfoDto;
import cn.cgs.ymcc.dto.CourseSaveDto;
import cn.cgs.ymcc.service.ICourseService;
import cn.cgs.ymcc.domain.Course;
import cn.cgs.ymcc.query.CourseQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import cn.cgs.ymcc.utils.LoginContext;
import cn.cgs.ymcc.vo.CourseDetailDataVo;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/course")
@Slf4j
public class CourseController {

    @Autowired
    public ICourseService courseService;

    /**
     * 根据课程id查询课程详情数据
     */
    @RequestMapping(value = "detail/data/{courseId}",method = RequestMethod.GET)
    public JSONResult detail(@PathVariable("courseId") Long courseId){
        CourseDetailDataVo courseDetailDataVo = courseService.detail(courseId);
        return JSONResult.success(courseDetailDataVo);
    }


    /**
     * 课程上线操作
     * @param courseIds
     * @return
     */
    @PreAuthorize("hasAuthority('course:onLineCourse')")
    @RequestMapping(value="/onLineCourse",method= RequestMethod.POST)
    public JSONResult onLineCourse(@RequestBody List<Long> courseIds){
        courseService.onLineCourse(courseIds);
        return JSONResult.success();
    }

    /**
     * 根据课程id，查询课程info
     */
    @RequestMapping(value="/info/{courseId}",method= RequestMethod.GET)
    public JSONResult info(@PathVariable("courseId") String courseId){
        /**
         * this.courses = data.courseInfos;
         * this.totalAmount = data.totalAmount;
         */
        CourseInfoDto courseInfoDto = courseService.info(courseId);
        return JSONResult.success(courseInfoDto);
    }


    /**
    * 保存和修改公用的
    */
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult save(@RequestBody @Valid CourseSaveDto courseSaveDto){
        courseService.save(courseSaveDto);
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@PathVariable("id") Long id){
        courseService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@PathVariable("id")Long id){
        return JSONResult.success(courseService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @PreAuthorize("hasAuthority('course:list')")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        Login login = LoginContext.getLogin();
        log.info("当前登录用户认证信息：{}",login);

        return JSONResult.success(courseService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    @PreAuthorize("hasAuthority('course:pagelist')")
    public JSONResult page(@RequestBody CourseQuery query){
        Page<Course> page = new Page<Course>(query.getPage(),query.getRows());
        page = courseService.selectPage(page);
        return JSONResult.success(new PageList<Course>(page.getTotal(),page.getRecords()));
    }
}

package cn.cgs.ymcc.api;

import cn.cgs.ymcc.result.JSONResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name = "service-course")
public interface CourseFeignAPI {
    @GetMapping(value="/course/info/{courseId}")
    JSONResult info(@PathVariable("courseId") String courseId);

}

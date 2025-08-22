package cn.cgs.ymcc.api;

import cn.cgs.ymcc.result.JSONResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name = "service-media")
public interface MediaFeignAPI {
    @RequestMapping(value="/mediaFile/selectMediaFileByCourseId/{courseId}",method= RequestMethod.GET)
    JSONResult selectMediaFileByCourseId(@PathVariable("courseId") Long courseId);
}

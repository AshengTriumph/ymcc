package cn.cgs.ymcc.api;

import cn.cgs.ymcc.doc.CourseDoc;
import cn.cgs.ymcc.result.JSONResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "service-search")
public interface SearchFeignAPI {
    @PostMapping("/es/save")
    JSONResult save(@RequestBody List<CourseDoc> courseDocs);
}

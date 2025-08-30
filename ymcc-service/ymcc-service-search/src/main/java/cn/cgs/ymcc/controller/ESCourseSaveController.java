package cn.cgs.ymcc.controller;

import cn.cgs.ymcc.doc.CourseDoc;
import cn.cgs.ymcc.dto.CourseSearchDto;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import cn.cgs.ymcc.service.ESCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
//@RequestMapping("/es")
public class ESCourseSaveController {

    @Autowired
    private ESCourseService esCourseService;
    /**
     *
     * @param courseDocs
     * @return
     */
    @PostMapping("/es/save")
    @PreAuthorize("hasAuthority('es:save')")
    public JSONResult save(@RequestBody List<CourseDoc> courseDocs) {
        esCourseService.save(courseDocs);
        return JSONResult.success();
    }


    @PostMapping("course/search")
    public JSONResult search(@RequestBody CourseSearchDto courseSearchDto) {
        PageList<CourseDoc> courseDocs = esCourseService.search(courseSearchDto);
        return JSONResult.success(courseDocs);
    }

}

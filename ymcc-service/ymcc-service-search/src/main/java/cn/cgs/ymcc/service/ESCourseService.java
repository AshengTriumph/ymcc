package cn.cgs.ymcc.service;

import cn.cgs.ymcc.doc.CourseDoc;
import cn.cgs.ymcc.dto.CourseSearchDto;
import cn.cgs.ymcc.result.PageList;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ESCourseService {
    void save(List<CourseDoc> courseDocs);

    /**
     * 列表页查询
     * @param courseSearchDto
     * @return
     */
    PageList<CourseDoc> search(CourseSearchDto courseSearchDto);
}

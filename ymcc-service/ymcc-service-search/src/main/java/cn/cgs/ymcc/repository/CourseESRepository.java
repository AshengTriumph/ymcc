package cn.cgs.ymcc.repository;

import cn.cgs.ymcc.doc.CourseDoc;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * CourseType:文档类型
 * Long：id的数据类型
 * @Repository：交给spring容器管理
 */
@Repository
public interface CourseESRepository extends ElasticsearchRepository<CourseDoc,Long> {
}

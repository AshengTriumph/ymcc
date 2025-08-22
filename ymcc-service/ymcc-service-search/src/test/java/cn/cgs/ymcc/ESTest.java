package cn.cgs.ymcc;

import cn.cgs.ymcc.doc.CourseDoc;
import cn.cgs.ymcc.repository.CourseESRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@RunWith(SpringRunner.class)
public class ESTest {
    @Autowired
    private ElasticsearchRestTemplate elasticsearchTemplate;

    @Autowired
    private CourseESRepository courseESRepository;
    @Test
    public void test1() {
        //创建索引
        elasticsearchTemplate.createIndex(CourseDoc.class);

        //创建映射
        elasticsearchTemplate.putMapping(CourseDoc.class);

    }

    @Test
    public void test2() {
        List<CourseDoc> courseDocList = new ArrayList<>();
        for (long i = 0; i < 10; i++) {
            CourseDoc courseDoc = new CourseDoc();
            courseDoc.setId(i);
            courseDoc.setName("java课程: "+i);
            courseDoc.setForUser("java小白: "+i);
            courseDoc.setCourseTypeId(i);
            courseDocList.add(courseDoc);
        }
        courseESRepository.saveAll(courseDocList);
    }

    @Test
    public void test3() {
        courseESRepository.deleteById(9L);
    }
    @Test
    public void test4() {
        courseESRepository.findAll().forEach(System.out::println);
    }
}

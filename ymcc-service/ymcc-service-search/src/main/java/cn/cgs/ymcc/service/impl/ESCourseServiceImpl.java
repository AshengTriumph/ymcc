package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.doc.CourseDoc;
import cn.cgs.ymcc.dto.CourseSearchDto;
import cn.cgs.ymcc.repository.CourseESRepository;
import cn.cgs.ymcc.repository.HighlightResultMapper;
import cn.cgs.ymcc.result.PageList;
import cn.cgs.ymcc.service.ESCourseService;
import org.apache.commons.lang.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.aggregation.AggregatedPage;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ESCourseServiceImpl implements ESCourseService {

    //这个对象做高亮显示不生效
    @Autowired
    private CourseESRepository courseESRepository;

    @Autowired
    private ElasticsearchRestTemplate restTemplate;

    @Autowired
    private HighlightResultMapper highlightResultMapper;


    @Override
    public void save(List<CourseDoc> courseDocs) {
        //校验数据是否为空
        if(courseDocs!=null||courseDocs.size()>0){
            courseESRepository.saveAll(courseDocs);
        }

    }

    @Override
    public PageList<CourseDoc> search(CourseSearchDto param){


        NativeSearchQueryBuilder builder = new NativeSearchQueryBuilder();


        if(StringUtils.isNotEmpty(param.getSortField())){
            String fieldName="price";
            switch(param.getSortField().toLowerCase()){
                case "xp" : fieldName = "onlineTime"; break;
                case "pl" : fieldName = "commentCount"; break;
                case "rq" : fieldName = "viewCount"; break;
                case "xl" : fieldName = "saleCount"; break;
            }
            SortOrder sortOrder = SortOrder.DESC;

            if(StringUtils.isNotEmpty(param.getSortType())&&
                    param.getSortType().equalsIgnoreCase("asc")){
                sortOrder = SortOrder.ASC;
            }


            // 指定查询条件
            builder.withSort(new FieldSortBuilder(fieldName).order(sortOrder));
        }



        // 分页
        builder.withPageable(PageRequest.of(param.getPage()-1,param.getRows()));

        // 条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();


        // 关键字
        if(StringUtils.isNotEmpty(param.getKeyword())){
            boolQueryBuilder.must(QueryBuilders.matchQuery("name",param.getKeyword()));
        }



        // 分类，等级，价格等。。
        if(param.getCourseTypeId()!=null){
            boolQueryBuilder.filter(QueryBuilders.termQuery("courseTypeId",
                    param.getCourseTypeId()));
        }

        if(StringUtils.isNotEmpty(param.getGradeName())){
            boolQueryBuilder.filter(QueryBuilders.termQuery("gradeName",
                    param.getGradeName()));
        }

        if(null != param.getPriceMin()){
            boolQueryBuilder.filter(QueryBuilders.rangeQuery("price").
                    gte(param.getPriceMin()));
        }

        if(null != param.getPriceMax()){
            boolQueryBuilder.filter(QueryBuilders.rangeQuery("price").
                    gte(param.getPriceMax()));
        }



        builder.withQuery(boolQueryBuilder);



        //Page<CourseDoc> page = courseESRepository.search(builder.build());

        HighlightBuilder.Field  highlightField = new HighlightBuilder.Field("name")
                .preTags("<span style='color:red'>")
                .postTags("</span>");

        builder.withHighlightFields(highlightField);

        AggregatedPage<CourseDoc> page = restTemplate.queryForPage(builder.build(), CourseDoc.class, highlightResultMapper);



        // 总条数，  每页数据
        return new PageList(page.getTotalElements(),page.getContent());

    }
}

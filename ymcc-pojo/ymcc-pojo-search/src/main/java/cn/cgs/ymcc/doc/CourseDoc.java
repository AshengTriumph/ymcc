package cn.cgs.ymcc.doc;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "course",type = "_doc")
public class CourseDoc {
    @Id
    private Long id;

    //课程名称 Text:分词  Keyword:不分词
    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_max_word")
    private String name;

    //适用 用户
    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_max_word")
    private String forUser;

    //课程类型id
    @Field(type = FieldType.Long)
    private Long courseTypeId;

    //课程等级
    @Field(type = FieldType.Keyword)
    private String gradeName;

    //开课 时间
    @Field(type = FieldType.Date)
    private String startTime;

    //课程 结束时间
    @Field(type = FieldType.Date)
    private String endTime;

    //封面
    @Field(type = FieldType.Keyword)
    private String pic;

    //上线 时间
    @Field(type = FieldType.Date)
    private String onlineTime;

    //课程讲师
    @Field(type = FieldType.Text)
    private String teacherNames;

    //收费1 免费2
    @Field(type = FieldType.Keyword)
    private Integer charge;

    // 价格
    private BigDecimal price;

    // 原价
    private BigDecimal priceOld;

    //销量
    @Field(type = FieldType.Integer)
    private Long saleCount;

    //浏览量
    @Field(type = FieldType.Integer)
    private Long viewCount;

    //评论数
    @Field(type = FieldType.Integer)
    private Long commentCount;

}

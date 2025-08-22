package cn.cgs.ymcc.vo;

import cn.cgs.ymcc.domain.CourseType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseTypeCrumbsVo {
    private CourseType ownerProductType; //自己
    private List<CourseType> otherProductTypes; //兄弟

}

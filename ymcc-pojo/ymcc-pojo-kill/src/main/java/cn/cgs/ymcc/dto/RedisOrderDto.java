package cn.cgs.ymcc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisOrderDto {
    private String OrderNo;
    private BigDecimal totalAmount;
    private Long loginId;
    private String courseName;
    private Long courseId;

    private String coursePic ;

}

package cn.cgs.ymcc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateOrderStatusDto {
    private String orderNo;
    private Integer statusOrder;
    private Date updateTime;
}

package cn.cgs.ymcc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlaceOrderDto {
    //课程id
    private List<Long> courseIds;
    //支付方式
    private Integer payType;
    // 订单token 防止重复提交订单
    private String token;
    //订单类型 0：非秒杀 1：秒杀订单
    private Integer type;
}

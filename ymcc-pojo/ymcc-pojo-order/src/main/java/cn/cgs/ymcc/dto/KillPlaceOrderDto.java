package cn.cgs.ymcc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KillPlaceOrderDto {
    private String orderNo;
    private Integer payType;
    private String token ;
}

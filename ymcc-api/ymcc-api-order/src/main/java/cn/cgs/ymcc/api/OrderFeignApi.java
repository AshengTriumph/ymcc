package cn.cgs.ymcc.api;

import cn.cgs.ymcc.dto.UpdateOrderStatusDto;
import cn.cgs.ymcc.result.JSONResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "service-order")
public interface OrderFeignApi {
    @PostMapping(value = "/courseOrder/updateOrderStatus")
    JSONResult updateOrderStatus(@RequestBody UpdateOrderStatusDto updateOrderStatusDto);
}

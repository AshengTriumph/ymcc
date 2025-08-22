package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.domain.PayOrder;
import cn.cgs.ymcc.dto.AlipayNotifyDto;
import cn.cgs.ymcc.dto.ApplyDto;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.service.IPayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/pay")
public class PayController {

    @Autowired
    private IPayOrderService payOrderService;
    /**
     * 根据支付订单ID orderNo 查询支付订单是否生成
     */
    @RequestMapping("/checkPayOrder/{orderNo}")
    public JSONResult checkPayOrder(@PathVariable("orderNo") String orderNo) {
         PayOrder payOrder = payOrderService.checkPayOrder(orderNo);
         if (payOrder == null){
             return JSONResult.error();
         }
        return JSONResult.success();
    }

    /**
     * 支付
     */
    @PostMapping("/apply")
    public JSONResult apply(@RequestBody ApplyDto applyDto){
        //返回一个form表单
        String form =  payOrderService.apply(applyDto);
        return JSONResult.success(form);

    }

    /**
     * 异步回调函数
     */
    @PostMapping("/notifyPay")
    public String asyncNotify(AlipayNotifyDto alipayNotifyDto){

        try{
            return payOrderService.asyncNotify(alipayNotifyDto);
        }catch (Exception e){
            e.printStackTrace();
            return "fail";
        }

    }

    /**
     * 根据订单号查询订单状态，支付宝那边
     */
    @GetMapping("/queryOrderStatus/{orderNo}")
    public JSONResult queryOrderStatus(@PathVariable("orderNo") String orderNo){
        String resp = payOrderService.queryOrderStatus(orderNo);
        return JSONResult.success(resp);
    }
}

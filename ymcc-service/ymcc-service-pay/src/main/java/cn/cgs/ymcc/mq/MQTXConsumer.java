package cn.cgs.ymcc.mq;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.PayOrder;
import cn.cgs.ymcc.service.IPayOrderService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 短信推送消息
 */

@RocketMQMessageListener(
        topic = BusinessConstants.MQ_TOPIC_ORDER,
        selectorExpression = BusinessConstants.MQ_TAGS_COURSEORDER_PAYORDER,
        consumerGroup = "service-pay-consumer")
@Component
@Slf4j
public class MQTXConsumer implements RocketMQListener<MessageExt> {
    @Autowired
    private IPayOrderService payOrderService;

    @Override
    public void onMessage(MessageExt messageExt) {
        //消息: payOrder
        if (messageExt!= null&& messageExt.getBody() != null&& messageExt.getBody().length > 0){
            String message = new String(messageExt.getBody(), StandardCharsets.UTF_8);

            //转成PayOrder对象
            PayOrder payOrder = JSONObject.parseObject(message, PayOrder.class);

            //根据订单号查询订单以及支付单信息
            Wrapper<PayOrder> ww = new EntityWrapper<>();
            ww.eq("order_no", payOrder.getOrderNo());
            PayOrder payOrderDB = payOrderService.selectOne(ww);
            if (payOrderDB == null){
                payOrderService.insert(payOrder);
            }
        }
    }
}

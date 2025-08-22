package cn.cgs.ymcc.mq;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.CourseOrder;
import cn.cgs.ymcc.domain.PayOrder;
import cn.cgs.ymcc.service.IPayOrderService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * 订单未支付 延迟消息监听
 */

@RocketMQMessageListener(
        topic = BusinessConstants.ROCKETMQ_TOPIC_ORDER_LEAVE_TIMEOUT,
        selectorExpression = BusinessConstants.ROCKETMQ_TAGS_ORDER_LEAVE_TIMEOUT,
        consumerGroup = "service-order-consumer-delay",
        messageModel = MessageModel.BROADCASTING // 广播消费
)
@Component
@Slf4j
public class MQConsumerOrderDelay implements RocketMQListener<MessageExt> {
    @Autowired
    private IPayOrderService payOrderService;
    @Override
    public void onMessage(MessageExt messageExt) {
        //1.获取消息
        String orderNo = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        try {
            // 添加延时，确保支付宝有足够时间处理订单
            Thread.sleep(5000); // 等待5秒
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        //查询订单状态
        Wrapper<PayOrder> ww = new EntityWrapper<PayOrder>();
        ww.eq("order_no", orderNo);
        PayOrder payOrder = payOrderService.selectOne(ww);
        if (payOrder.getPayStatus() == 0){
            //修改订单状态，2 ---> 取消订单
            payOrder.setPayStatus(PayOrder.ORDER_CANCEL);
            payOrderService.updateById(payOrder);

            //通知支付宝 该订单已超时未支付，请关闭订单
            payOrderService.cancelOrder(orderNo);

            log.info("支付单超时取消订单成功,订单号:{}，订单状态：{}", orderNo,PayOrder.ORDER_CANCEL);
        }else {
            log.info("支付单已支付,订单号:{}，订单状态：{}", orderNo,PayOrder.PAY_SUCCESS);
        }


    }
}

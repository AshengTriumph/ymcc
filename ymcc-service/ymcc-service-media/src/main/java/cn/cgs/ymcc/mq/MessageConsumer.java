package cn.cgs.ymcc.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
//@Component
@RocketMQMessageListener(topic = "message",selectorExpression = "sms",consumerGroup = "message-media-group")
public class MessageConsumer implements RocketMQListener<MessageExt> {
    //消费的方法
    @Override
    public void onMessage(MessageExt messageExt) {
        byte[] body = messageExt.getBody();
        String message = new String(body, StandardCharsets.UTF_8);
        log.info("消费的消息是:{}",message);

    }
}

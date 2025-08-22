package cn.cgs.ymcc.mq;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.MessageSms;
import cn.cgs.ymcc.domain.MessageStation;
import cn.cgs.ymcc.dto.MessageSmsDto;
import cn.cgs.ymcc.dto.MessageStationDto;
import cn.cgs.ymcc.dto.UserPhoneIPDto;
import cn.cgs.ymcc.service.IMessageSmsService;
import cn.cgs.ymcc.service.IMessageStationService;
import com.alibaba.fastjson.JSONObject;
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
        topic = BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TOPIC,
        selectorExpression = BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_SMS,
        consumerGroup = "service-common-consumer-sms")
@Component
@Slf4j
public class MQConsumerSMS implements RocketMQListener<MessageExt> {
    @Autowired
    private IMessageSmsService messageSmsService;
    @Override
    public void onMessage(MessageExt messageExt) {
        //1.获取消息
        String message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        MessageSmsDto messageSmsDto = JSONObject.parseObject(message, MessageSmsDto.class);
        //2.保存消息到数据库

        List<MessageSms> messageSmsList = new ArrayList<>();
        List<UserPhoneIPDto> userPhoneIPDtos = messageSmsDto.getUserPhoneIPDtos();
        userPhoneIPDtos.forEach(userPhoneIPDto -> {
            MessageSms messageSms = new MessageSms();
            BeanUtils.copyProperties(messageSmsDto, messageSms);
            messageSms.setUserId(userPhoneIPDto.getUserId());
            messageSms.setIp(userPhoneIPDto.getIp());
            messageSms.setSendTime(new Date());
            messageSmsList.add(messageSms);
        });
        messageSmsService.insertBatch(messageSmsList);


        log.info("消息消费：短信推送成功");
    }
}

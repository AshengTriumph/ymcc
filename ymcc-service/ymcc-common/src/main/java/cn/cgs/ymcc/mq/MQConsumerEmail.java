package cn.cgs.ymcc.mq;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.MessageEmail;
import cn.cgs.ymcc.domain.MessageSms;
import cn.cgs.ymcc.dto.MessageEmailDto;
import cn.cgs.ymcc.dto.MessageSmsDto;
import cn.cgs.ymcc.dto.UserEmailDto;
import cn.cgs.ymcc.dto.UserPhoneIPDto;
import cn.cgs.ymcc.service.IMessageEmailService;
import cn.cgs.ymcc.service.IMessageSmsService;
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
 * 邮件推送消息
 */

@RocketMQMessageListener(
        topic = BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TOPIC,
        selectorExpression = BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_EMAIL,
        consumerGroup = "service-common-consumer-email")
@Component
@Slf4j
public class MQConsumerEmail implements RocketMQListener<MessageExt> {
    @Autowired
    private IMessageEmailService messageEmailService;
    @Override
    public void onMessage(MessageExt messageExt) {
        //1.获取消息
        String message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        MessageEmailDto messageEmailDto = JSONObject.parseObject(message, MessageEmailDto.class);
        //2.保存消息到数据库

        List<MessageEmail> messageEmails = new ArrayList<>();
        List<UserEmailDto> userEmailDtos = messageEmailDto.getUserEmailDtos();
        userEmailDtos.forEach(userEmailDto -> {
            MessageEmail messageEmail = new MessageEmail();
            BeanUtils.copyProperties(messageEmailDto, messageEmail);
            messageEmail.setSendTime(new Date());
            messageEmail.setUserId(userEmailDto.getUserId());
            messageEmail.setEmail(userEmailDto.getEmail());
            messageEmails.add(messageEmail);
        });
        messageEmailService.insertBatch(messageEmails);

        log.info("消息消费：邮件推送成功");


    }
}

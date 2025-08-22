package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.MediaFile;
import cn.cgs.ymcc.service.IMediaSenderService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MediaSenderServiceImpl implements IMediaSenderService {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    @Override
    public Boolean send(MediaFile mediaFile) {
        if (mediaFile == null){
            throw new RuntimeException("mediaFile消息体为空");
        }
        //topic:
        SendResult result = rocketMQTemplate.syncSend(BusinessConstants.ROCKETMQ_TOPIC_MEDIA+":"+BusinessConstants.ROCKETMQ_TAGS_MEDIA,
                MessageBuilder.withPayload(JSONObject.toJSONString(mediaFile)).build());
        log.info("消息发送结果：{}",result);
        return result.getSendStatus()==SendStatus.SEND_OK;
    }
}

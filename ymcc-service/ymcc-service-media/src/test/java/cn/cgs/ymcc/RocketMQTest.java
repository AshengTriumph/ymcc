package cn.cgs.ymcc;

import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
public class RocketMQTest {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    @Test
    public void test1(){
        //topic: message  tag: sms1
        rocketMQTemplate.sendOneWay("message:sms1","这是单向消息");

    }
    @Test
    public void test2(){
        //发送同步消息
        //topic: message  tag: sms
        SendResult sendResult = rocketMQTemplate.syncSend("message:sms",
                MessageBuilder.withPayload("这是同步消息").build());
        System.out.println(sendResult);
    }

    @Test
    public void test3(){
        //发送异步消息
        rocketMQTemplate.asyncSend("message:sms3", "这是异步消息",
                new SendCallback() {
                    @Override
                    public void onSuccess(SendResult sendResult) {
                        //发送成功要调用的 方法
                        System.out.println(sendResult);
                    }

                    @Override
                    public void onException(Throwable throwable) {
                        //发送失败要调用的 方法
                        System.out.println(throwable.getMessage());

                    }
                });
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}

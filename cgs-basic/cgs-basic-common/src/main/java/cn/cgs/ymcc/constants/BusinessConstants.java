package cn.cgs.ymcc.constants;

public class BusinessConstants {


    //RocketMQ======================================

    //超时未支付的 延迟消息的 topic
    public static final String ROCKETMQ_TOPIC_ORDER_LEAVE_TIMEOUT = "rocketmq_topic_order_leave_timeout";
    //超时未支付的 延迟消息的 tags
    public static final String ROCKETMQ_TAGS_ORDER_LEAVE_TIMEOUT = "rocketmq_tags_order_leave_timeout";


    //订单服务，发送事务消息，监听器组的名字
    public static final String MQ_COURSEORDER_PAY_GROUP_TRANSACTION = "mq_courseorder_pay_group_transaction";
    //订单服务，发送事务消息，监听器的topic
    public static final String MQ_TOPIC_ORDER =  "rocketmq_topic_order";
    //订单服务，发送事务消息，监听器的tags
    public static final String MQ_TAGS_COURSEORDER_PAYORDER =  "rocketmq_tags_courseorder_payorder";

    //媒体推流服务发送消息
    public static final String ROCKETMQ_TOPIC_MEDIA="rocketmq_topic_media";
    public static final String ROCKETMQ_TAGS_MEDIA="rocketmq_tags_media";
    //消费者 组
    public static final String ROCKETMQ_CONSUMER_GROUP_MEDIA="rocketmq_consumer_group_media";
    //推送消息 topic
    public static final String ROCKETMQ_COURSE_PUBLISH_MESSAGE_TOPIC = "publish_message_topic";
    //站内消息的tags
    public static final String ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_STATION = "publish_message_tags_station";
    //短信消息的tags
    public static final String ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_SMS = "publish_message_tags_sms";
    //邮件消息的tags
    public static final String ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_EMAIL = "publish_message_tags_email";

    //RocketMQ======================================

    //redis++++++++++++++++++++++++++++++++++++++++++++++++++

    //课程类型树形结构redis缓存键：Key前缀码：course_type_tree_data
    public static final String REDIS_COURSE_TYPE_TREE_DATA="course_type_tree_data";

    //手机注册业务键：Key前缀码：phone_register:
    public static final String PHONE_REGISTER="phone_register:";

    //防止重复提交订单的键
    public static final String REDIS_PREVENT_RESUBMIT_ORDER="prevent_resubmit_order:%s:%s";

    //redis++++++++++++++++++++++++++++++++++++++++++++++++++




}

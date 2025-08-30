package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.api.CourseFeignAPI;
import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.CourseOrder;
import cn.cgs.ymcc.domain.CourseOrderItem;
import cn.cgs.ymcc.domain.PayOrder;
import cn.cgs.ymcc.dto.*;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.CourseOrderMapper;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.service.ICourseOrderItemService;
import cn.cgs.ymcc.service.ICourseOrderService;
import cn.cgs.ymcc.util.CodeGenerateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.client.producer.TransactionSendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-19
 */
@Service
@Slf4j
public class CourseOrderServiceImpl extends ServiceImpl<CourseOrderMapper, CourseOrder> implements ICourseOrderService {

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Autowired
    private CourseFeignAPI courseFeignAPI;

    @Autowired
    private ICourseOrderItemService courseOrderItemService;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Autowired
    private CourseOrderMapper courseOrderMapper;

    @Override
    public String placeOrder(PlaceOrderDto placeOrderDto) {
        // 1.校验 TODO: 2025-08-19 订单生成 校验
        List<Long> courseIds = placeOrderDto.getCourseIds();
        Integer payType = placeOrderDto.getPayType();
        String token = placeOrderDto.getToken();
        Integer type = placeOrderDto.getType();

        //2.token 校验
        Long loginId = 3L;//模拟登录用户id
        Long courseId = courseIds.get(0);
        String key = String.format(BusinessConstants.REDIS_PREVENT_RESUBMIT_ORDER, loginId, courseId);
        Object redisToken = redisTemplate.opsForValue().get(key);
        if (redisToken == null || !redisToken.toString().equals(token)) {
            throw new GlobalException("请勿重复提交订单");
        }


        //远程调用service-course服务
        //3.生成订单和订单明细表
        //t_course_order
        String join = StringUtils.join(courseIds, ",");
        JSONResult jsonResult = courseFeignAPI.info(join);
        Object data = jsonResult.getData();
        String jsonString = JSONObject.toJSONString(data);
        //CourseInfoDto
        CourseInfoDto courseInfoDto = JSONObject.parseObject(jsonString, CourseInfoDto.class);
        BigDecimal totalAmount = courseInfoDto.getTotalAmount();
        List<CourseDto> courseInfos = courseInfoDto.getCourseInfos();

        //创建一个t_course_order
        CourseOrder courseOrder = new CourseOrder();
        Date date = new Date();
        courseOrder.setCreateTime(date);
        courseOrder.setUpdateTime(date);
        //生成一个随机orderNo
        String orderNo = CodeGenerateUtils.generateOrderSn(loginId);
        courseOrder.setOrderNo(orderNo);
        courseOrder.setTotalAmount(totalAmount);
        courseOrder.setTotalCount(courseInfos.size());
        courseOrder.setStatusOrder(CourseOrder.PAY_NO);
        courseOrder.setUserId(loginId);
        courseOrder.setTitle(courseInfos.get(0).getCourse().getName());
        courseOrder.setPayType(payType);

//        insert(courseOrder);

        //订单明细操作
        //t_course_order_item
        List<CourseOrderItem> courseOrderItems = new ArrayList<>();
        for (CourseDto courseInfo : courseInfos){
            CourseOrderItem courseOrderItem = new CourseOrderItem();
            courseOrderItem.setCreateTime(date);
            courseOrderItem.setUpdateTime(date);
            courseOrderItem.setAmount(courseInfo.getCourseMarket().getPrice());
            courseOrderItem.setCourseId(courseInfo.getCourse().getId());
            courseOrderItem.setCourseName(courseInfo.getCourse().getName());
            courseOrderItem.setCoursePic(courseInfo.getCourse().getPic());
            courseOrderItem.setOrderNo(orderNo);
            courseOrderItem.setCount(1);

            courseOrderItems.add(courseOrderItem);
        }
        courseOrder.setCourseOrderItemList(courseOrderItems);
        //添加订单明细
//        courseOrderItemService.insertBatch(courseOrderItems);

        //准备一个payOrder
        PayOrder payOrder = new PayOrder();
        payOrder.setCreateTime(date);
        payOrder.setUpdateTime(date);
        payOrder.setAmount(totalAmount);
        payOrder.setPayType(payType);
        payOrder.setOrderNo(orderNo);
        payOrder.setUserId(loginId);
        payOrder.setSubject(courseInfos.get(0).getCourse().getName());
        payOrder.setPayStatus(PayOrder.PAY_NO);



        //发送事务消息
        TransactionSendResult transactionSendResult = rocketMQTemplate.sendMessageInTransaction(
                //事务监听器组名字
                BusinessConstants.MQ_COURSEORDER_PAY_GROUP_TRANSACTION,
                //主题：标签
                BusinessConstants.MQ_TOPIC_ORDER + ":" + BusinessConstants.MQ_TAGS_COURSEORDER_PAYORDER,
                //消息：用作保存支付单
                MessageBuilder.withPayload(JSON.toJSONString(payOrder)).build(),
                //参数：用作保存课程订单和明细
                courseOrder);

        SendStatus sendStatus = transactionSendResult.getSendStatus();
        if (sendStatus != SendStatus.SEND_OK) {
            throw new GlobalException("事务消息发送失败");
        }

        //发送延迟消息，为了处理超时未支付
        SendResult sendResult = rocketMQTemplate.syncSend(
                BusinessConstants.ROCKETMQ_TOPIC_ORDER_LEAVE_TIMEOUT + ":" +
                        BusinessConstants.ROCKETMQ_TAGS_ORDER_LEAVE_TIMEOUT,
                MessageBuilder.withPayload(orderNo).build(),
                1000 * 5,
                3);//10秒之后消费
        log.info("发送延迟消息结果：{}",sendResult);
        SendStatus sendStatus1 = sendResult.getSendStatus();
        if (sendStatus1 != SendStatus.SEND_OK) {
            log.error("延迟消息发送失败:"+sendResult);
            //存表   人工干预
        }

        //删除redis中的token
        redisTemplate.delete(key);

        return orderNo;
    }

    @Override
    public void saveOrderAndItem(CourseOrder courseOrder) {
        //根据订单编号 orderNo 查询
        Wrapper<CourseOrder> ww = new EntityWrapper<>();
        ww.eq("order_no", courseOrder.getOrderNo());
        CourseOrder courseOrderDB = selectOne(ww);
        if (courseOrderDB != null){
            throw new GlobalException("订单重复提交");
        }
        insert(courseOrder);
        List<CourseOrderItem> courseOrderItemList = courseOrder.getCourseOrderItemList();
        courseOrderItemService.insertBatch(courseOrderItemList);
    }

    @Override
    public void updateOrderStatus(UpdateOrderStatusDto updateOrderStatusDto) {
        //1.参数校验

        courseOrderMapper.updateOrderStatus(updateOrderStatusDto);

    }

    @Override
    public String killPlaceOrder(KillPlaceOrderDto killPlaceOrderDto) {
        //1.校验
        //2.token 校验
        //3.从Redis中查询预售订单
        //4.生成订单和订单明细表 支付单对象
        //5.发送事务消息
        //6.发送延迟消息
        // 7.删除Redis中的token
        //8.从Redis中删除预创订单
        return null;
    }
}

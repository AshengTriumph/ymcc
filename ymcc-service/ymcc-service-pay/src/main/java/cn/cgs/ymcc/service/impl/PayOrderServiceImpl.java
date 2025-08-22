package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.api.OrderFeignApi;
import cn.cgs.ymcc.domain.AlipayInfo;
import cn.cgs.ymcc.domain.PayFlow;
import cn.cgs.ymcc.domain.PayOrder;
import cn.cgs.ymcc.dto.AlipayNotifyDto;
import cn.cgs.ymcc.dto.ApplyDto;
import cn.cgs.ymcc.dto.UpdateOrderStatusDto;
import cn.cgs.ymcc.mapper.PayOrderMapper;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.service.IAlipayInfoService;
import cn.cgs.ymcc.service.IPayFlowService;
import cn.cgs.ymcc.service.IPayOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.kernel.Config;
import com.alipay.easysdk.kernel.util.ResponseChecker;
import com.alipay.easysdk.payment.common.models.AlipayTradeCancelResponse;
import com.alipay.easysdk.payment.common.models.AlipayTradeQueryResponse;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-21
 */
@Service
@Slf4j
public class PayOrderServiceImpl extends ServiceImpl<PayOrderMapper, PayOrder> implements IPayOrderService {
    @Autowired
    private IAlipayInfoService alipayInfoService;

    @Autowired
    private PayOrderMapper payOrderMapper;

    @Autowired
    private IPayFlowService payFlowService;

    @Autowired
    private OrderFeignApi orderFeignApi;

    @Override
    public String asyncNotify(@Valid AlipayNotifyDto alipayNotifyDto) {
        //1.参数校验



        try {
            //2.参数验签，防止数据被篡改
            Map<String,String> parameters = JSONObject.parseObject(JSONObject.toJSONString(alipayNotifyDto), Map.class);
            Boolean flag = Factory.Payment.Common().verifyNotify(parameters);
            if (!flag){
                return "fail";
            }
            //3.验证该通知数据中的out_trade_no是否为商家系统的订单号 orderNo
            //4.判断total_amount是否为订单的实际金额
            //5.验证通知中的seller_id（或者seller_email)是否为 out_trade_no对应的操作方
            //6.验证通知中的app_id是否为商家系统中的app_id

            //7.自己的业务逻辑
            //7.1修改支付单状态，增加流水记录
            Date now = new Date();
            Integer payStatus = 0;
            if (alipayNotifyDto.getTrade_status().equals(AlipayNotifyDto.TRADE_CLOSED)){
                payStatus = 2;
            }
            if (alipayNotifyDto.getTrade_status().equals(AlipayNotifyDto.TRADE_SUCCESS)
                    || alipayNotifyDto.getTrade_status().equals(AlipayNotifyDto.TRADE_FINISHED)){
                payStatus = 1;
            }
            //三个参数：订单编号，支付状态，更新时间
            payOrderMapper.updateStatusByOrderNo(alipayNotifyDto.getOut_trade_no(),now,payStatus);

            //增加流水记录
            PayFlow payFlow = new PayFlow();
            payFlow.setNotifyTime( now);
            payFlow.setSubject(alipayNotifyDto.getSubject());
            payFlow.setOutTradeNo(alipayNotifyDto.getOut_trade_no());
            payFlow.setTradeStatus(alipayNotifyDto.getTrade_status());
            payFlow.setCode(alipayNotifyDto.getCode());
            payFlow.setMsg(alipayNotifyDto.getMsg());
            payFlow.setPaySuccess(alipayNotifyDto.isTradeSuccess());
            payFlow.setTotalAmount(new BigDecimal(alipayNotifyDto.getTotal_amount()));
            payFlow.setResultDesc("支付状态为："+((alipayNotifyDto.getTrade_status().equals(AlipayNotifyDto.TRADE_SUCCESS)
                    ||alipayNotifyDto.getTrade_status().equals(AlipayNotifyDto.TRADE_FINISHED))?"成功":"失败"));
            payFlowService.insert(payFlow);
            //7.2修改课程订单状态 ========= 订单服务
            UpdateOrderStatusDto updateOrderStatusDto = new UpdateOrderStatusDto();
            updateOrderStatusDto.setOrderNo(alipayNotifyDto.getOut_trade_no());
            updateOrderStatusDto.setStatusOrder(payStatus);
            JSONResult jsonResult = orderFeignApi.updateOrderStatus(updateOrderStatusDto);
            log.info("订单状态更新结果：{}",jsonResult);

            return "success";

            //TODO: 课程服务
            //7.3 t_course_user_learn  ---> 增加一条记录 ---> 课程服务

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "fail";
    }

    @Override
    public void cancelOrder(String orderNo) {
        if (!StringUtils.isEmpty(orderNo)){
            int retryCount = 0;
            int maxRetries = 5;
            boolean success = false;
            while (retryCount < maxRetries && !success){
                log.info("关闭支付宝订单，订单号：{}，第{}次尝试", orderNo, retryCount + 1);
                try {
                    AlipayTradeCancelResponse response = Factory.Payment.Common().cancel(orderNo);


                    if (response != null) {
                        log.info("关闭订单结果：{}", response.getHttpBody());

                        // 检查响应结果
                        if ("10000".equals(response.getCode())) {
                            String action = response.getAction();
                            log.info("订单关闭成功，订单号：{}，执行动作：{}", orderNo, action);

                            // 如果action不为null且为有效值，则认为成功
                            if (StringUtils.isNotBlank(action)) {
                                if ("close".equals(action) || "refund".equals(action)) {
                                    success = true;
                                    log.info("订单关闭处理完成，订单号：{}，动作：{}", orderNo, action);
                                }
                            } else {
                                // action为null，可能是处理延迟，需要重试
                                log.warn("订单关闭动作为空，可能需要重试，订单号：{}", orderNo);
                            }
                        } else {
                            log.error("订单关闭失败，订单号：{}，错误码：{}，错误信息：{}",
                                    orderNo, response.getCode(), response.getMsg());
                        }
                    }
                    if (!success) {
                        retryCount++;
                        if (retryCount < maxRetries) {
                            // 逐渐增加等待时间
                            long waitTime = 2000 * (retryCount + 1); // 2秒, 4秒, 6秒...
                            log.info("等待{}毫秒后重试...", waitTime);
                            Thread.sleep(waitTime);
                        }
                    }
                } catch (Exception e) {
                    retryCount++;
                    log.warn("关闭订单异常，订单号：{}，第{}次尝试，错误：{}", orderNo, retryCount, e.getMessage());
                    if (retryCount < maxRetries) {
                        try {
                            long waitTime = 3000 * retryCount;
                            log.info("异常等待{}毫秒后重试...", waitTime);
                            Thread.sleep(waitTime);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            }
            if (!success) {
                log.error("关闭订单最终失败，订单号：{}，请人工处理", orderNo);
                // 可以在这里添加告警机制，通知人工处理
            } else {
                log.info("订单关闭成功，订单号：{}", orderNo);
            }

        }
    }

    @Override
    public String queryOrderStatus(String orderNo) {
        try {
            AlipayTradeQueryResponse query = Factory.Payment.Common().query(orderNo);
            return query.getHttpBody();// 返回查询结果
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "error";
    }

    @Override
    public PayOrder checkPayOrder(String orderNo) {
        //校验 订单号
        if (StringUtils.isEmpty(orderNo)){
            throw new RuntimeException("订单号不存在");
        }
        Wrapper<PayOrder> ww = new EntityWrapper<>();
        ww.eq("order_no", orderNo);
        PayOrder payOrder = selectOne(ww);
        return payOrder;

    }

    @Override
    public String apply(ApplyDto applyDto) {
        //前端给了就用前端的，没有就用数据库中默认的
        String returnUrl = applyDto.getCallUrl();
        String orderNo = applyDto.getOrderNo();
        Integer payType = applyDto.getPayType();

        //查询数据库中的 t_alipay_info
        List<AlipayInfo> alipayInfos = alipayInfoService.selectList(null);
        AlipayInfo alipayInfo = alipayInfos.get(0);
        // 1. 设置参数（全局只需设置一次）
        Factory.setOptions(getOptions(alipayInfo));

        //根据订单编号查询支付单
        Wrapper<PayOrder> ww = new EntityWrapper<PayOrder>();
        ww.eq("order_no", orderNo);
        PayOrder payOrder = selectOne(ww);


        try {
            /*// 2. 发起API调用（以创建当面付收款二维码为例）
            AlipayTradePrecreateResponse response = Payment.FaceToFace()
                    .preCreate("Apple iPhone11 128G", "2234567890", "5799.00");*/
            //String subject, String outTradeNo, String totalAmount, String returnUrl
            AlipayTradePagePayResponse response = Factory.Payment.Page().pay(
                    payOrder.getSubject(),
                    orderNo,
                    payOrder.getAmount().toString(),
                    returnUrl);
            // 3. 处理响应或异常
            if (ResponseChecker.success(response)) {
                return response.getBody();
            } else {
                System.err.println("调用失败，原因：" + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("调用遭遇异常，原因：" + e.getMessage());
            throw new RuntimeException(e.getMessage(), e);
        }
        return null;
    }


    //发送支付请求的参数
    public Config getOptions(AlipayInfo alipayInfo) {

        Config config = new Config();
        config.protocol = alipayInfo.getProtocol();
        config.gatewayHost = alipayInfo.getGatewayHost();
        config.signType = alipayInfo.getSignType();
        config.appId = alipayInfo.getAppId();
        // 为避免私钥随源码泄露，推荐从文件中读取私钥字符串而不是写入源码中
        config.merchantPrivateKey = alipayInfo.getMerchantPrivateKey();
        //注：如果采用非证书模式，则无需赋值上面的三个证书路径，改为赋值如下的支付宝公钥字符串即可
        config.alipayPublicKey = alipayInfo.getAlipayPublicKey();
        //可设置异步通知接收服务地址（可选）
        config.notifyUrl = alipayInfo.getNotifyUrl();
        return config;
    }
}

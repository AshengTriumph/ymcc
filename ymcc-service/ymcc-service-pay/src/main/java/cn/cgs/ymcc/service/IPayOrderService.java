package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.PayOrder;
import cn.cgs.ymcc.dto.AlipayNotifyDto;
import cn.cgs.ymcc.dto.ApplyDto;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-21
 */
public interface IPayOrderService extends IService<PayOrder> {

    /**
     * 根据支付订单ID orderNo 查询支付订单是否生成
     * @param orderNo
     * @return
     */
    PayOrder checkPayOrder(String orderNo);

    /**
     * 申请支付
     * @param applyDto
     * @return
     */
    String apply(ApplyDto applyDto);

    /**
     * 支付宝异步回调
     * @param alipayNotifyDto
     * @return
     */
    String asyncNotify(AlipayNotifyDto alipayNotifyDto);

    /**
     * 关闭订单
     * @param orderNo
     */
    void cancelOrder(String orderNo);

    /**
     * 根据订单号查询支付宝订单状态
     * @param orderNo
     */
    String queryOrderStatus(String orderNo);
}

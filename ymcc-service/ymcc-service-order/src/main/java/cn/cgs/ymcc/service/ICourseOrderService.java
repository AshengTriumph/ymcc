package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.CourseOrder;
import cn.cgs.ymcc.dto.KillPlaceOrderDto;
import cn.cgs.ymcc.dto.PlaceOrderDto;
import cn.cgs.ymcc.dto.UpdateOrderStatusDto;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-19
 */
public interface ICourseOrderService extends IService<CourseOrder> {

    /**
     * 生成订单和订单明细
     * @param placeOrderDto
     * @return
     */
    String placeOrder(PlaceOrderDto placeOrderDto);

    /**
     * 保存订单和订单明细
     * @param courseOrder
     */
    void saveOrderAndItem(CourseOrder courseOrder);

    /**
     * 根据订单编号更新订单状态
     * @param updateOrderStatusDto
     */
    void updateOrderStatus(UpdateOrderStatusDto updateOrderStatusDto);

    /**
     * 秒杀下单
     * @param killPlaceOrderDto
     * @return
     */
    String killPlaceOrder(KillPlaceOrderDto killPlaceOrderDto);
}

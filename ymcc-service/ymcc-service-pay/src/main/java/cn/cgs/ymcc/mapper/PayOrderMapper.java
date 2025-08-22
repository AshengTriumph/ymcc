package cn.cgs.ymcc.mapper;

import cn.cgs.ymcc.domain.PayOrder;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author whale
 * @since 2025-08-21
 */
@Mapper
public interface PayOrderMapper extends BaseMapper<PayOrder> {

    /**
     * 根据订单号修改订单状态
     * @param out_trade_no
     * @param now
     * @param payStatus
     */
    void updateStatusByOrderNo(@Param("out_trade_no") String out_trade_no, @Param("now") Date now, @Param("payStatus") Integer payStatus);
}

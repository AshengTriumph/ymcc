package cn.cgs.ymcc.mapper;

import cn.cgs.ymcc.domain.CourseOrder;
import cn.cgs.ymcc.dto.UpdateOrderStatusDto;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author whale
 * @since 2025-08-19
 */
@Mapper
public interface CourseOrderMapper extends BaseMapper<CourseOrder> {

    /**
     * 根据订单编号 更新订单状态
     * @param updateOrderStatusDto
     */
    void updateOrderStatus(UpdateOrderStatusDto updateOrderStatusDto);
}

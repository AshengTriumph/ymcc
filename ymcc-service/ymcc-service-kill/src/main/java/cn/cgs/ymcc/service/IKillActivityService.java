package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.KillActivity;
import cn.cgs.ymcc.dto.KillActivityDto;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-26
 */
public interface IKillActivityService extends IService<KillActivity> {

    /**
     * 保存并添加秒杀活动
     * @param killActivitydto
     */
    void save(KillActivityDto killActivitydto);

    /**
     * 发布秒杀活动
     * @param id
     */
    void publish(Long id);
}

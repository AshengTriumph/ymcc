package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.User;
import cn.cgs.ymcc.dto.RegisterParamsDto;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 会员登录账号 服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
public interface IUserService extends IService<User> {

    /**
     * 手机注册
     * @param registerParamsDto
     */
    void phoneRegister(RegisterParamsDto registerParamsDto);
}

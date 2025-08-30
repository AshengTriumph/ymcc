package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.dto.LoginDto;
import com.baomidou.mybatisplus.service.IService;

import java.util.Map;

/**
 * <p>
 * 登录表 服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
public interface ILoginService extends IService<Login> {

    /**
     * 登录
     * @param loginDto
     * @return
     */
    Map<String, Object> login(LoginDto loginDto);
}

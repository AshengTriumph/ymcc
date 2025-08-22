package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.mapper.LoginMapper;
import cn.cgs.ymcc.service.ILoginService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 登录表 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Service
public class LoginServiceImpl extends ServiceImpl<LoginMapper, Login> implements ILoginService {

}

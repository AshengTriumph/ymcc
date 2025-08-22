package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.LoginLog;
import cn.cgs.ymcc.mapper.LoginLogMapper;
import cn.cgs.ymcc.service.ILoginLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 登录记录 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Service
public class LoginLogServiceImpl extends ServiceImpl<LoginLogMapper, LoginLog> implements ILoginLogService {

}

package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.LoginRole;
import cn.cgs.ymcc.mapper.LoginRoleMapper;
import cn.cgs.ymcc.service.ILoginRoleService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户和角色中间表 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Service
public class LoginRoleServiceImpl extends ServiceImpl<LoginRoleMapper, LoginRole> implements ILoginRoleService {

}

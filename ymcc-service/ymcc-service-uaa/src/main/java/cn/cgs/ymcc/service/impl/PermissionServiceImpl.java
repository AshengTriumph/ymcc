package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.Permission;
import cn.cgs.ymcc.mapper.PermissionMapper;
import cn.cgs.ymcc.service.IPermissionService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 权限表 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements IPermissionService {

}

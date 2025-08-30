package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.Permission;
import cn.cgs.ymcc.mapper.PermissionMapper;
import cn.cgs.ymcc.service.IPermissionService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public List<Permission> queryPermissionByLoginId(Long id) {

        return permissionMapper.queryPermissionByLoginId(id);
    }
}

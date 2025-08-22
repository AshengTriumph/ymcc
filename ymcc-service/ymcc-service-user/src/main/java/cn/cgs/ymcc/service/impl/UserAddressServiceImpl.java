package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.UserAddress;
import cn.cgs.ymcc.mapper.UserAddressMapper;
import cn.cgs.ymcc.service.IUserAddressService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 收货地址 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements IUserAddressService {

}

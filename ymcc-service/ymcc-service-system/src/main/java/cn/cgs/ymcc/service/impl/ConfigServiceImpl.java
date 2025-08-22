package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.Config;
import cn.cgs.ymcc.mapper.ConfigMapper;
import cn.cgs.ymcc.service.IConfigService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 参数配置表 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-09
 */
@Service
public class ConfigServiceImpl extends ServiceImpl<ConfigMapper, Config> implements IConfigService {

}

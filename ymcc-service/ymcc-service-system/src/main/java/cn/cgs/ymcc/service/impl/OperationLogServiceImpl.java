package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.OperationLog;
import cn.cgs.ymcc.mapper.OperationLogMapper;
import cn.cgs.ymcc.service.IOperationLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 操作日志记录 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-09
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements IOperationLogService {

}

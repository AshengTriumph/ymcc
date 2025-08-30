package cn.cgs.ymcc.mapper;

import cn.cgs.ymcc.domain.Permission;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 权限表 Mapper 接口
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    /**
     * 根据用户id查询权限
     *
     * @param id
     * @return
     */
    List<Permission> queryPermissionByLoginId(Long id);
}

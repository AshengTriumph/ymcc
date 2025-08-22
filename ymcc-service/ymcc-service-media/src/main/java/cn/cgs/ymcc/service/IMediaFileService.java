package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.MediaFile;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author whale
 * @since 2025-08-13
 */
public interface IMediaFileService extends IService<MediaFile> {

    /**
     * 根据课程id查询课程媒资列表
     * @param courseId
     * @return
     */
    List<MediaFile> selectMediaFileByCourseId(Long courseId);
}

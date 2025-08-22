package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.MediaFile;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.MediaFileMapper;
import cn.cgs.ymcc.service.IMediaFileService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-13
 */
@Service
public class MediaFileServiceImpl extends ServiceImpl<MediaFileMapper, MediaFile> implements IMediaFileService {

    @Override
    public List<MediaFile> selectMediaFileByCourseId(Long courseId) {
        if (courseId == null){
            throw new GlobalException("课程ID不能为空");
        }
        Wrapper<MediaFile> ww = new EntityWrapper<>();
        ww.eq("course_id",courseId);
        List<MediaFile> mediaFiles = selectList(ww);
        return mediaFiles;
    }
}

package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.IMediaFileService;
import cn.cgs.ymcc.domain.MediaFile;
import cn.cgs.ymcc.query.MediaFileQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mediaFile")
public class MediaFileController {

    @Autowired
    public IMediaFileService mediaFileService;

    @RequestMapping(value="/selectMediaFileByCourseId/{courseId}",method= RequestMethod.GET)
    public JSONResult selectMediaFileByCourseId(@PathVariable("courseId") Long courseId){
        List<MediaFile> mediaFiles = mediaFileService.selectMediaFileByCourseId(courseId);
        return JSONResult.success(mediaFiles);
    }

    /**
    * 保存和修改公用的
    */
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody MediaFile mediaFile){
        if(mediaFile.getId()!=null){
            mediaFileService.updateById(mediaFile);
        }else{
            mediaFileService.insert(mediaFile);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@PathVariable("id") Long id){
        mediaFileService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@PathVariable("id")Long id){
        return JSONResult.success(mediaFileService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(mediaFileService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody MediaFileQuery query){
        Page<MediaFile> page = new Page<MediaFile>(query.getPage(),query.getRows());
        page = mediaFileService.selectPage(page);
        return JSONResult.success(new PageList<MediaFile>(page.getTotal(),page.getRecords()));
    }
}

package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.ISystemdictionaryService;
import cn.cgs.ymcc.domain.Systemdictionary;
import cn.cgs.ymcc.query.SystemdictionaryQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/systemdictionary")
@Api(value = "SystemdictionaryController", description = "系统字典接口")
public class SystemdictionaryController {

    @Autowired
    public ISystemdictionaryService systemdictionaryService;

    /**
    * 保存和修改公用的
    */
    @ApiOperation(value = "saveOrUpdate",notes = "保存或修改系统字典",response = JSONResult.class)
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody Systemdictionary systemdictionary){
        if(systemdictionary.getId()!=null){
            systemdictionaryService.updateById(systemdictionary);
        }else{
            systemdictionaryService.insert(systemdictionary);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @ApiOperation(value = "delete",notes = "删除系统字典",response = JSONResult.class)
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@ApiParam (value = "id",required = true)@PathVariable("id") Long id){
        systemdictionaryService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @ApiOperation(value = "get",notes = "获取系统字典",response = JSONResult.class)
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@ApiParam (value = "id",required = true) @PathVariable("id")Long id){
        return JSONResult.success(systemdictionaryService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @ApiOperation(value = "list",notes = "查询所有系统字典",response = JSONResult.class)
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(systemdictionaryService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @ApiOperation(value = "page",notes = "带条件分页查询系统字典",response = JSONResult.class)
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody SystemdictionaryQuery query){
        Page<Systemdictionary> page = new Page<Systemdictionary>(query.getPage(),query.getRows());
        page = systemdictionaryService.selectPage(page);
        return JSONResult.success(new PageList<Systemdictionary>(page.getTotal(),page.getRecords()));
    }
}

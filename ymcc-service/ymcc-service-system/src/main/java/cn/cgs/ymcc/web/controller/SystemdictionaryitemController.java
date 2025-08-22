package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.ISystemdictionaryitemService;
import cn.cgs.ymcc.domain.Systemdictionaryitem;
import cn.cgs.ymcc.query.SystemdictionaryitemQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/systemdictionaryitem")
@Api(value = "SystemdictionaryitemController", description = "系统字典项接口")
public class SystemdictionaryitemController {

    @Autowired
    public ISystemdictionaryitemService systemdictionaryitemService;

    /**
    * 保存和修改公用的
    */

    @ApiOperation(value = "saveOrUpdate",notes = "保存或修改系统字典项",response = JSONResult.class)
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody Systemdictionaryitem systemdictionaryitem){
        if(systemdictionaryitem.getId()!=null){
            systemdictionaryitemService.updateById(systemdictionaryitem);
        }else{
            systemdictionaryitemService.insert(systemdictionaryitem);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @ApiOperation(value = "delete",notes = "删除系统字典项",response = JSONResult.class)
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@ApiParam (value = "id",required = true)@PathVariable("id") Long id){
        systemdictionaryitemService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @ApiOperation(value = "get",notes = "获取系统字典项",response = JSONResult.class)
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@ApiParam (value = "id",required = true) @PathVariable("id")Long id){
        return JSONResult.success(systemdictionaryitemService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @ApiOperation(value = "list",notes = "查询所有系统字典项",response = JSONResult.class)
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(systemdictionaryitemService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @ApiOperation(value = "page",notes = "带条件分页查询系统字典项",response = JSONResult.class)
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody SystemdictionaryitemQuery query){
        Page<Systemdictionaryitem> page = new Page<Systemdictionaryitem>(query.getPage(),query.getRows());
        page = systemdictionaryitemService.selectPage(page);
        return JSONResult.success(new PageList<Systemdictionaryitem>(page.getTotal(),page.getRecords()));
    }
}

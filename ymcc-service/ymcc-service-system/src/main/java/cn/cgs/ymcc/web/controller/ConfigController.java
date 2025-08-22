package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.IConfigService;
import cn.cgs.ymcc.domain.Config;
import cn.cgs.ymcc.query.ConfigQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/config")
@Api(value = "ConfigController", description = "系统配置接口")
public class ConfigController {

    @Autowired
    public IConfigService configService;

    /**
    * 保存和修改公用的
    */
    @ApiOperation(value = "saveOrUpdate",notes = "保存或修改系统配置",response = JSONResult.class )
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody Config config){
        if(config.getId()!=null){
            configService.updateById(config);
        }else{
            configService.insert(config);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @ApiOperation(value = "delete",notes = "删除系统配置",response = JSONResult.class )
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@ApiParam(name = "id",required = true) @PathVariable("id") Long id){
        configService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @ApiOperation(value = "get",notes = "获取系统配置",response = JSONResult.class )
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@PathVariable("id")Long id){
        return JSONResult.success(configService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @ApiOperation(value = "list",notes = "查询所有系统配置",response = JSONResult.class )
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(configService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @ApiOperation(value = "page",notes = "带条件分页查询系统配置",response = JSONResult.class )
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody ConfigQuery query){
        Page<Config> page = new Page<Config>(query.getPage(),query.getRows());
        page = configService.selectPage(page);
        return JSONResult.success(new PageList<Config>(page.getTotal(),page.getRecords()));
    }
}

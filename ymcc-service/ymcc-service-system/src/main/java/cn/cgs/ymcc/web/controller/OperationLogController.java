package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.IOperationLogService;
import cn.cgs.ymcc.domain.OperationLog;
import cn.cgs.ymcc.query.OperationLogQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/operationLog")
@Api(value = "OperationLogController", description = "操作日志接口")
public class OperationLogController {

    @Autowired
    public IOperationLogService operationLogService;

    /**
    * 保存和修改公用的
    */
    @ApiOperation(value = "saveOrUpdate",notes = "保存或修改操作日志",response = JSONResult.class)
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody OperationLog operationLog){
        if(operationLog.getId()!=null){
            operationLogService.updateById(operationLog);
        }else{
            operationLogService.insert(operationLog);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @ApiOperation(value = "delete",notes = "删除操作日志",response = JSONResult.class)
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@ApiParam (value = "id",required = true) @PathVariable("id") Long id){
        operationLogService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @ApiOperation(value = "get",notes = "获取操作日志",response = JSONResult.class)
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@ApiParam (value = "id",required = true)@PathVariable("id")Long id){
        return JSONResult.success(operationLogService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @ApiOperation(value = "list",notes = "查询所有操作日志",response = JSONResult.class)
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(operationLogService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @ApiOperation(value = "page",notes = "带条件分页查询操作日志",response = JSONResult.class)
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody OperationLogQuery query){
        Page<OperationLog> page = new Page<OperationLog>(query.getPage(),query.getRows());
        page = operationLogService.selectPage(page);
        return JSONResult.success(new PageList<OperationLog>(page.getTotal(),page.getRecords()));
    }
}

package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.IDepartmentService;
import cn.cgs.ymcc.domain.Department;
import cn.cgs.ymcc.query.DepartmentQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/department")
@Api(value = "DepartmentController", description = "部门接口")
public class DepartmentController {

    @Autowired
    public IDepartmentService departmentService;

    /**
    * 保存和修改公用的
    */
    @ApiOperation(value = "saveOrUpdate",notes = "保存或修改部门",response = JSONResult.class)
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody Department department){
        if(department.getId()!=null){
            departmentService.updateById(department);
        }else{
            departmentService.insert(department);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @ApiOperation(value = "delete",notes = "删除部门",response = JSONResult.class)
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@ApiParam (value = "id",required = true) @PathVariable("id") Long id){
        departmentService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @ApiOperation(value = "get",notes = "获取部门",response = JSONResult.class)
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@ApiParam (value = "id",required = true)@PathVariable("id")Long id){
        return JSONResult.success(departmentService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @ApiOperation(value = "list",notes = "查询所有部门",response = JSONResult.class)
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(departmentService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @ApiOperation(value = "page",notes = "带条件分页查询部门",response = JSONResult.class)
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody DepartmentQuery query){
        Page<Department> page = new Page<Department>(query.getPage(),query.getRows());
        page = departmentService.selectPage(page);
        return JSONResult.success(new PageList<Department>(page.getTotal(),page.getRecords()));
    }
}

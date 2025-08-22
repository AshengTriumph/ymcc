package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.service.IEmployeeService;
import cn.cgs.ymcc.domain.Employee;
import cn.cgs.ymcc.query.EmployeeQuery;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.result.PageList;
import com.baomidou.mybatisplus.plugins.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/employee")
@Api(value = "EmployeeController", description = "员工接口")
public class EmployeeController {

    @Autowired
    public IEmployeeService employeeService;

    /**
    * 保存和修改公用的
    */
    @ApiOperation(value = "saveOrUpdate",notes = "保存或修改员工",response = JSONResult.class)
    @RequestMapping(value="/save",method= RequestMethod.POST)
    public JSONResult saveOrUpdate(@RequestBody @Valid Employee employee){
        if(employee.getId()!=null){
            employeeService.updateById(employee);
        }else{
            employeeService.insert(employee);
        }
        return JSONResult.success();
    }

    /**
    * 删除对象
    */
    @ApiOperation(value = "delete",notes = "删除员工",response = JSONResult.class)
    @RequestMapping(value="/{id}",method=RequestMethod.DELETE)
    public JSONResult delete(@ApiParam (value = "id",required = true) @PathVariable("id") Long id){
        employeeService.deleteById(id);
        return JSONResult.success();
    }

    /**
   * 获取对象
   */
    @ApiOperation(value = "get",notes = "获取员工",response = JSONResult.class)
    @RequestMapping(value = "/{id}",method = RequestMethod.GET)
    public JSONResult get(@ApiParam (value = "id",required = true)@PathVariable("id")Long id){
        return JSONResult.success(employeeService.selectById(id));
    }


    /**
    * 查询所有对象
    */
    @ApiOperation(value = "list",notes = "查询所有员工",response = JSONResult.class)
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    public JSONResult list(){
        return JSONResult.success(employeeService.selectList(null));
    }


    /**
    * 带条件分页查询数据
    */
    @ApiOperation(value = "page",notes = "带条件分页查询员工",response = JSONResult.class)
    @RequestMapping(value = "/pagelist",method = RequestMethod.POST)
    public JSONResult page(@RequestBody EmployeeQuery query){
        //TODO:带条件的分页查询（模糊查询）
        Page<Employee> page = new Page<Employee>(query.getPage(),query.getRows());
        page = employeeService.selectPage(page);
        return JSONResult.success(new PageList<Employee>(page.getTotal(),page.getRecords()));
    }
}

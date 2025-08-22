package cn.cgs.ymcc.api;

import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.result.JSONResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient("service-uaa")
public interface LoginFeignAPI {
    @RequestMapping(value="/login/register",method= RequestMethod.POST)
    public JSONResult register(@RequestBody Login login);
}

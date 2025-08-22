package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TokenController {
    @Autowired
    private TokenService tokenService;
    /**
     * 生成一个token
     * @param courseId
     * @return
     */
    @RequestMapping("/createToken/{courseId}")
    public JSONResult getToken(@PathVariable("courseId") Long courseId) {
        String token = tokenService.getToken(courseId);
        return JSONResult.success(token);
    }

}

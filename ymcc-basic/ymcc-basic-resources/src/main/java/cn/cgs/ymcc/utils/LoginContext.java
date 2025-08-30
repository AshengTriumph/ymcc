package cn.cgs.ymcc.utils;

import cn.cgs.ymcc.domain.Login;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
public class LoginContext {
    public static Login getLogin(){
        String string = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();

//        log.info("当前登录用户认证信息：{}",string);

        Login login = JSONObject.parseObject(string, Login.class);

//        log.info("登陆人id：{}",login.getId() );

        return login;

    }
}

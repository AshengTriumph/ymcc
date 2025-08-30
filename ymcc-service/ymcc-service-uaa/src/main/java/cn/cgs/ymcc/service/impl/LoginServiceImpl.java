package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.dto.LoginDto;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.LoginMapper;
import cn.cgs.ymcc.service.ILoginService;
import cn.cgs.ymcc.util.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import netscape.javascript.JSObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 登录表 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Slf4j
@Service
public class LoginServiceImpl extends ServiceImpl<LoginMapper, Login> implements ILoginService {

    @Value("${ymcc.authurl}")
    private String authurl;

    @Override
    public Map<String, Object> login(LoginDto loginDto) {
        Integer type = loginDto.getType();
        String username = loginDto.getUsername();
        String password = loginDto.getPassword();


        Wrapper<Login> ww =new EntityWrapper<>();
        ww.eq("username",username);
        Login login = selectOne(ww);

        if (login== null){
            throw new GlobalException("用户不存在");
        }
        if (!Objects.equals(login.getType(), type)){
            throw new GlobalException("用户类型不匹配,走错了.....");
        }

        //拼接获取token的 url
        String url = String.format(authurl, login.getClientId(), login.getClientSecret(), username, password);
        //发送http请求，获取token
        String s = HttpUtil.sendPost(url, null);

        log.info("发送http请求结果:{}",s);


        return JSONObject.parseObject(s, Map.class);
    }
}

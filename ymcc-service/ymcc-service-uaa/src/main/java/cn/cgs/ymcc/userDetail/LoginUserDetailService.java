package cn.cgs.ymcc.userDetail;

import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.domain.Permission;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.service.ILoginService;
import cn.cgs.ymcc.service.IPermissionService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
public class LoginUserDetailService implements UserDetailsService {
    @Autowired
    private ILoginService loginService;

    @Autowired
    private IPermissionService permissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //根据用户名查询用户信息
        Wrapper<Login> ww = new EntityWrapper<>();
        ww.eq("username", username);
        Login login = loginService.selectOne(ww);
        if(login == null){
            throw new GlobalException("用户名不正确");
        }
        //查询用户对应的权限信息
        List<Permission> permissionList = permissionService.queryPermissionByLoginId(login.getId());
        //创建权限集合
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        for (Permission permission : permissionList) {
            authorities.add(new SimpleGrantedAuthority(permission.getSn()));

        }
//        String jsonString = JSONObject.toJSONString(login);
        Login login1 = new Login();
        login1.setId(login.getId());
        login1.setUsername(login.getUsername());
        User user = new User(
                JSONObject.toJSONString(login1),
                login.getPassword(),
                login.getEnabled(),
                login.getAccountNonExpired(),
                login.getCredentialsNonExpired(),
                login.getAccountNonLocked(),
                authorities);

        return user;
    }
}

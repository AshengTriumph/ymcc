package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.api.LoginFeignAPI;
import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.domain.Login;
import cn.cgs.ymcc.domain.User;
import cn.cgs.ymcc.domain.UserAccount;
import cn.cgs.ymcc.domain.UserBaseInfo;
import cn.cgs.ymcc.dto.CodeDto;
import cn.cgs.ymcc.dto.RegisterParamsDto;
import cn.cgs.ymcc.exception.GlobalException;
import cn.cgs.ymcc.mapper.UserMapper;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.service.IUserAccountService;
import cn.cgs.ymcc.service.IUserBaseInfoService;
import cn.cgs.ymcc.service.IUserService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import sun.misc.Unsafe;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 会员登录账号 服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Autowired
    private LoginFeignAPI loginFeignAPI;

    @Autowired
    private IUserAccountService userAccountService;

    @Autowired
    private IUserBaseInfoService userBaseInfoService;
    /**
     * 手机注册
     * @param registerParamsDto
     */
    @Override
    @GlobalTransactional    // 分布式事务
    public void phoneRegister(RegisterParamsDto registerParamsDto) {
        String phone = registerParamsDto.getMobile();
        String password = registerParamsDto.getPassword();
        String code = registerParamsDto.getSmsCode();
        Integer regChannel = registerParamsDto.getRegChannel();
        // 1.校验
        if (StringUtils.isEmpty(phone)
                || StringUtils.isEmpty(password)
                || StringUtils.isEmpty(code)
                || StringUtils.isEmpty(regChannel)){
            throw new GlobalException("参数不能为空");

        }
        // 2.校验验证码
        String key = BusinessConstants.PHONE_REGISTER + phone;
        Object obj = redisTemplate.opsForValue().get(key);
        if (obj == null){
            throw new GlobalException("验证码已过期,请重新获取");
        }
        CodeDto value = (CodeDto) obj;
        if (!value.getCode().equals( code)){
            throw new GlobalException("验证码错误");
        }
        // 3.校验手机号是否已注册
        Wrapper<User> www = new EntityWrapper<User>();
        www.eq("phone",phone);
        User userDB = selectOne(www);
        if (userDB != null){
            throw new GlobalException("手机号已注册");
        }
        // 4.注册 插入数据库 t_user, t_user_account, t_user_base_info,t_login
        //先添加t_login 返回自增login_id
        Login login = new Login();
        login.setUsername(phone);
        login.setPassword(password);
        login.setType(1);
        login.setEnabled(true);
        login.setAccountNonExpired(true);
        login.setCredentialsNonExpired(true);
        login.setAccountNonLocked(true);
        JSONResult jsonResult = loginFeignAPI.register(login);
        Object data = jsonResult.getData();
        String jsonString = JSONObject.toJSONString(data);
        Login loginFromDB = JSONObject.parseObject(jsonString, Login.class);
        Long login_id = loginFromDB.getId();

        //再把login_id添加到user
        User user = new User();
        long now = new Date().getTime();
        user.setLoginId(login_id);
        user.setCreateTime( now);
        user.setUpdateTime(now);
        user.setPhone( phone);
        user.setNickName( phone);
        user.setBitState( 0L);
        user.setSecLevel( 0);
        user.setLoginId( login_id);
        insert(user);

        //t_user_account
        UserAccount userAccount = new UserAccount();
        userAccount.setId(user.getId());
        userAccount.setUsableAmount(new BigDecimal(0));
        userAccount.setFrozenAmount(new BigDecimal(0));
        userAccount.setCreateTime( now);
        userAccount.setUpdateTime(now);

        userAccountService.insert(userAccount);


        //t_user_base_info
        UserBaseInfo userBaseInfo = new UserBaseInfo();
        userBaseInfo.setId(user.getId());
        userBaseInfo.setCreateTime(now);
        userBaseInfo.setUpdateTime(now);
        userBaseInfo.setRegChannel(1);

        userBaseInfoService.insert(userBaseInfo);

        //删除验证码
        redisTemplate.delete(key);


    }
}

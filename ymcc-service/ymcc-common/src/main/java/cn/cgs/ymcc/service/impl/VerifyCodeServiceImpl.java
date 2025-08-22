package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.dto.CodeDto;
import cn.cgs.ymcc.service.VerifyCodeService;
import cn.cgs.ymcc.util.StrUtils;
import cn.cgs.ymcc.util.VerifyCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class VerifyCodeServiceImpl implements VerifyCodeService {
    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;
    @Override
    public void sendSmsCode(String phone) {
        //1.校验手机号是否存在
        if (StringUtils.isEmpty( phone)){
            throw new RuntimeException("手机号不存在");
        }
        //2.从Redis中查询code
        String key = BusinessConstants.PHONE_REGISTER + phone;
        CodeDto codeDto = (CodeDto) redisTemplate.opsForValue().get(key);
        String code = null;
        if (codeDto != null){
            //3.Redis中有验证码code
            //3.1 判断是否超过1分钟，没超过则提示用户，1分钟内不允许重复发送
            code = codeDto.getCode();
            if (new Date().getTime()-codeDto.getTimer()<60000 ){
                throw new RuntimeException("请勿重复发送验证码");
            }
            //3.2 超过1分钟，重新发送给用户，并刷新过期时间
            log.info("用户重新发送验证码,验证码为：{},有效时间为{}分钟",code,5);
            redisTemplate.opsForValue().set(key, codeDto,5, TimeUnit.MINUTES);

        }else {
            //4.Redis中没有code
            //4.1 生成code，存入Redis中，并发送给用户
//            code = VerifyCodeUtils.generateVerifyCode(4);
            code = StrUtils.getRandomString(4);
            //key: 业务键：手机号

//        String key = BusinessConstants.PHONE_REGISTER + phone;
            //value: {验证码.timer}
            Long timer = new Date().getTime() ;
            CodeDto value = new CodeDto(code, timer);
            log.info("用户发送验证码,验证码为：{},有效时间为{}分钟",code,5);
            redisTemplate.opsForValue().set(key, value,5, TimeUnit.MINUTES);
        }



    }
}

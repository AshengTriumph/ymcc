package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.service.TokenService;
import cn.cgs.ymcc.util.StrUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenServiceImpl implements TokenService {

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;
    @Override
    public String getToken(Long courseId) {
        // 生成token,存入redis中，5分钟后失效
        String token = StrUtils.getComplexRandomString(32);
        //没做登陆，默认是登陆的，loginId设为3
        long loginId = 3;
        //Redis的key ===> prevent_resubmit_order:loginId:courseId
//        String key = BusinessConstants.REDIS_PREVENT_RESUBMIT_ORDER+loginId+":"+courseId;
        String key =String.format(BusinessConstants.REDIS_PREVENT_RESUBMIT_ORDER,loginId,courseId);
        redisTemplate.opsForValue().set(
                key,
                token,
                5,
                TimeUnit.MINUTES);
        return token;
    }
}

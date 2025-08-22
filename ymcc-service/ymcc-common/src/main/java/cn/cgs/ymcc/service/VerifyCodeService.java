package cn.cgs.ymcc.service;

import org.springframework.stereotype.Service;

public interface VerifyCodeService {
    void sendSmsCode(String phone);
}

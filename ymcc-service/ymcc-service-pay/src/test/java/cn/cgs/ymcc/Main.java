package cn.cgs.ymcc;

import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.factory.Factory.Payment;
import com.alipay.easysdk.kernel.Config;
import com.alipay.easysdk.kernel.util.ResponseChecker;
import com.alipay.easysdk.payment.facetoface.models.AlipayTradePrecreateResponse;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;

public class Main {
    public static void main(String[] args){
        // 1. 设置参数（全局只需设置一次）
        Factory.setOptions(getOptions());
        try {
            /*// 2. 发起API调用（以创建当面付收款二维码为例）
            AlipayTradePrecreateResponse response = Payment.FaceToFace()
                    .preCreate("Apple iPhone11 128G", "2234567890", "5799.00");*/
            //String subject, String outTradeNo, String totalAmount, String returnUrl
            AlipayTradePagePayResponse response = Payment.Page().pay("测试使用",
                    "12345678901",
                    "0.01",
                    "http://www.baidu.com");
            // 3. 处理响应或异常
            if (ResponseChecker.success(response)) {
                System.out.println("调用成功");
            } else {
                System.err.println("调用失败，原因：" + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("调用遭遇异常，原因：" + e.getMessage());
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    private static Config getOptions() {
        Config config = new Config();
        config.protocol = "https";
        config.gatewayHost = "openapi-sandbox.dl.alipaydev.com";
        config.signType = "RSA2";
        config.appId = "9021000151637272";
        // 为避免私钥随源码泄露，推荐从文件中读取私钥字符串而不是写入源码中
        config.merchantPrivateKey = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCWFJElIt8y+JV4bkxox39z44RM1QILsk9Ae4bDin/bIAZNcNvFAFWK4m9SnGyHB4sFF/iAEVURHzNSmB2ox/QRtPh573ZmGT+4EqZN4e11xA+8v6MBHI3KZcpu74I/bG7RLO02hU4fKVcfvJlWdyqZRGYYxmNvUyS1TXMflEvgnkCgJEMxsOcJsNy2J6F3KxnVJeFqriWm466iUIqWKu4kyvZ1MZ+SMhr0cYIM5ir4NMr1hV7zNS+b1QmVUoB+eoiwykRk7JWC5Zd7sL1lbbPh+COvybZKMN9oDxQ8Hc1TgfDlvwwgB8x/QYx/EnCmt7o9Il2Xrh+111LWrkU0QksfAgMBAAECggEAaBln/AxOKTrH4rsPAPav7yB3Ghv9yUMrOZz1AxlESifSd1C6/9CVhTo+4Vxi4t5WjXftBFgBW1j67mVY3UOkhcuzNlDlHTiSPAmjlQ4K+c6+47tBQ3oc17D3Uy+Kdpet3iV9fH3GjFLOfdMBwTnzMFCDSNgDDKrtIVzRZ6wjXW8XQ29Brm+43ubg3CJh+mmYWTkXI5Ph/t4AZxfjrkn16e1LD5gSgArrg2vEfhcyhFFhxG0dvoQmuxwWY9G0X8H6gwNxsQBdEazXP7Skpyrs2wvN1Rodf9fmr5HoHHBpVhJeGpr+ZWWU7pmlvyzIkU4V9McW5sJ07MWV9t2JQS0DQQKBgQDNuE7Sm5M8ih+COKViqrwWZplKsz5QkYHq1DxpxlIPTLaXlkdlW8o84TJl7eF2lFtMDMn6LuV48+G3sRg6CiT2QK4NdEc26ujJW3NGo3gcftkUA/mdGFuQNPigjQXn0Lkj+coPTjNZEVgVeZjarelXUOx1inD1XNUFJapeHYoxTwKBgQC6wvGrkr2ENhxo2zju0INoG8Sqd+VMT5nhyAR073E51BAnEXJAeWQTBXQGS0MCSeZeeOr0+I/LNEX7oKu3bUJPfte4Lp2QUfzSj39/aKf/2l8tZpcDbztlQXqJuVcBU/+61sDplHrLXvZngeVaYMuNYUBToHlvsB2C1vat2G61MQKBgQCVwt0vGS8A3ZS+mjpcL+spa5ug9AgjYypvJ/6rCkNm+/PZOv/S3BXIaDDmX1zJlIs6O/018rn/aZwiu/vlFMl/s+qBxOqrIixBmh+7hvnD1Nx3Y8VuBfNycf2l88Qe1KZTeF8O8WEUMDotuA389KpwdGsPzq8ZEHHLg3YZeevGpQKBgQCouoDuOmef7+cg0JYSJC3kO9olDKcLl4r2Eef84WqRDUb+lON83m8MREv7d7l1cuB/D41ufrYipvpnCFS7JinXekhYbT0K6xeX/+73Y80L+PUuJlZe0vp9U3fqv5icaZBL88NcBDogTI4fG5rjWTntZCRiqUOtJRa0Y5N/ol76sQKBgFvm21x9borUFH+E0VV5PVxekP1gzxsYFsqY4OU/KbnH/1HJtO+waNSlQyEhNmApUq/w9i6mkORzIWGarn57YprRevp7PBQi7KuCmNROqk2pUHHH4rQ2D1lIvBmKZXKPAVd54Rc7AzSPj5OdhsTOsjJFYPs8xCWRC0n7dpGmt1Wq";
        //注：如果采用非证书模式，则无需赋值上面的三个证书路径，改为赋值如下的支付宝公钥字符串即可
        config.alipayPublicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAl7ofGfCN7GD/x6Uqfv1JoGDd5NOaEvS3jIS8fA2RC+FXFbNf+3l3m6XMZceOx9gkSjdvRtPul3rF3ejYLSMJVcq9Uj93CCn4HrTnyi63fec7ELYB3AnNG43KvPq7g0Zq07e5qjAGC/M3GEjm5mB7gPrhYuDOKHzvVmQahZWSn4HUCAt842thWlZ7lpMNB2rgCrNJ22onk338sdIklkMD9lOF47vltCRCGfTDLiDpXr41If+oLJMhFjS14H7ZrokRdcEytu4uMPR/PlJtpL67E5vcD0Lvtfc9Kr7GwolBNmMVY9NAvjzlbKMwCOD43A8NSzgWVoYgx9nxqJqvVvjL9QIDAQAB";
        //可设置异步通知接收服务地址（可选）
        config.notifyUrl = "http://localhost:10010/xxyy";
        return config;
    }
}
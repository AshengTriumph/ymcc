package cn.cgs.ymcc.exception;
/**
 * 全局异常处理
 * 自定义的业务异常类
 * @author cgs
 * @date 2019-05-07
 */
public class GlobalException extends RuntimeException {
    public GlobalException() {
    }
    public GlobalException(String message) {
        super(message);
    }

}

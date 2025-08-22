package cn.cgs.ymcc.exception;

import cn.cgs.ymcc.constants.ErrorCode;
import cn.cgs.ymcc.result.JSONResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @ClassName GlobalExceptionHandler
 * @Description: 全局异常处理
 **/
@RestControllerAdvice
public class GlobalExceptionHandler {
    //拦截异常 : 这个注解就可以拦截器 GlobleException 异常
    @ExceptionHandler(GlobalException.class)
    public JSONResult globalException(GlobalException e){
        e.printStackTrace();
        return JSONResult.error(e.getMessage());

    }


    //拦截器其他异常
    @ExceptionHandler(Exception.class)
    public JSONResult exception(Exception e){
        e.printStackTrace();
        return JSONResult.error(ErrorCode.NETWORK_ERROR);
    }

    //拦截器其他异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public JSONResult methodArgumentNotValidException(Exception e){
        e.printStackTrace();
        //获取错误信息提示，拼接成【用户名不能为空】【邮箱格式不正确】
        //TODO：
        return JSONResult.error(e.getMessage());
    }

}

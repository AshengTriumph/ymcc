package cn.cgs.ymcc.constants;

public enum ErrorCode {
    NETWORK_ERROR("10000","网络异常,稍后重试"),
    USER_NOT_EXIST("10001","用户不存在"),
    USER_PASSWORD_ERROR("10002","用户密码错误"),
    USER_NOT_LOGIN("10003","用户未登录"),
    USER_NOT_AUTH("10004","用户未授权"),
    USER_NOT_PERMISSION("10005","用户无权限"),
    USER_NOT_ROLE("10006","用户无角色");
    private String code;
    private String message;
    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

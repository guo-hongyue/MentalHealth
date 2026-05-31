package com.example.mental_health.common;

// 这是一个给前端返回数据的统一包装盒
public class Result<T> {
    private String code; // 状态码：200代表成功，500代表失败
    private String msg;  // 提示信息：比如"登录成功"或"密码错误"
    private T data;      // 真正要返回的数据

    // 成功时调用的方法
    public static <T> Result<T> success(T data, String msg) {
        Result<T> result = new Result<>();
        result.code = "200";
        result.msg = msg;
        result.data = data;
        return result;
    }

    // 失败时调用的方法
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.code = "500";
        result.msg = msg;
        return result;
    }

    // 下面是必须的 Getter 和 Setter 方法
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
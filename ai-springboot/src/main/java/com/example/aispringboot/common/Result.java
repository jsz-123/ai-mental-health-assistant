package com.example.aispringboot.common;

import lombok.Data;

@Data
public class Result<T> {
    private String code;
    private String msg;
    private T data;

    public static <T> Result<T> ok() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMsg());
        return result;
    }

    //方法的重载(接受用户参数data)
    public static <T> Result<T> ok(T data) {
        Result<T> result = ok();
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error() {
        Result<T> result = new Result<>();
        result.setCode("-1");
        result.setMsg("操作失败");
        return result;
    }
    //方法重载，允许用户自定义错误码和错误信息
    public static <T> Result<T> error(String code,String msg,T data) {
        Result<T> result = ok();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }
}

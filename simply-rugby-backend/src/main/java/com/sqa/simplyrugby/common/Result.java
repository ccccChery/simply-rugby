package com.sqa.simplyrugby.common;

import lombok.Data;
import org.sqa.simplyrugby.common.ResultCode;
/**
Result类型是给前端返回的统一对象类型，里面包含code，msg，data
<T>这里面的T是Type的意思，可以代替任何类型
所以我们可以写成Result<Products>,Result<User>
code对应的就是ResultCode中的code
msg对应的就是ResultCode中的message
data可以是任何类型，可以是User，可以是Product，也可以是List
code和msg也可以自己去定义写，但是建议在Result*/

@Data
public class Result<T> {
    //状态码，类型是Integer（整型，不带小数的数字）
    private Integer code;
    //返回给用户显示的消息，类型是String（字符串）
    //String（字符串，相当于一句话，可以理解为单个子串在一起，成为了一句话）
    private String msg;
    //返回给用户显示的数据，类型可以是任意的
    //（Integer、String、User、Product、List都可以）
    private T data;

    /**
     * success是不带参数的方法
     * 因为有static关键字所以是一个静态方法，
     * 可以直接调用Result.success()
     * 这个方法内部已经定义了返回的是ResultCode中SUCCESS的code和msg
     * 所以返回的就是200和“操作成功”，注意这里我说的是“数据”（数据是包含在Result中的）
     * 这个方法的返回类型就是Result类型
     */

    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMessage());
        return result;
    }

    /**
     * success是带参数的方法，用于需要返回给前端的数据时候用
     * 因为有static关键字所以是一个静态方法，
     * 可以直接调用Result.success(data)
     * 这个方法内部已经定义了返回的是ResultCode中SUCCESS的code和msg
     * 参数部分是data这个data可以是任意类型，
     * 比如User、Product、List<User>、List<Product>
     * 所以返回的就是200和"操作成功"以及数据部分，
     * 注意这里我说的是“数据”(数据是包含在Result中的)，
     * 这个方法的返回类型就是Result类型
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }


    /**
     * failed是不带参数的方法，用于需要返回给前端错误信息时候用
     * 因为有static关键字所以是一个静态方法,
     * 可以直接调用Result.failed()
     * 这个方法内部已经定义了返回的是ResultCode中FAILED的code和msg
     * 所以返回的就是500和"操作失败”,
     * 注意这里我说的是"数据”(数据是包含在Result中的)，
     * 这个方法的返回类型就是Result类型
     */
    public static <T> Result<T> failed() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.FAILED.getCode());
        result.setMsg(ResultCode.FAILED.getMessage());
        return result;
    }


    /**
     * failed是带参数的方法，用于需要返回给前端错误信息时候用,
     * 但是想自定义给用户返回的消息
     * 因为有static关键字所以是一个静态方法，
     * 可以直接调用Result.failed(msg)
     * 这个方法内部已经定义了返回的是ResultCode中FAILED的code
     * 但是msg是通过参数传过来的
     * 所以返回的就是500和msg,
     * 注意这里我说的是“数据”(数据是包含在Result中的)
     * 这个方法的返回类型就是Result类型
     */
    public static <T> Result<T> failed(String msg) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.FAILED.getCode());
        result.setMsg(msg);
        return result;
    }


    /**
     * failed是带参数的方法，用于需要返回给前端错误信息时候用
     * 参数是ResultCode，也就是说我们最终返回的code和message
     * 都在ResultCode中定义好
     * 因为有static关键字所以是一个静态方法,
     * 可以直接调用Result.failed(ResultCode.FAILED)
     * 参数举例:
     * ResultCode.USER_PASSWORD_ERROR
     * ResultCode.USER_NOT_EXIST
     * 这个方法内部已经定义了返回的是ResultCode中ResultCode的
     * code和message
     * 这个方法的返回类型就是Result类型
     */
    public static <T> Result<T> failed(ResultCode resultCode) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMsg(resultCode.getMessage());
        return result;
    }


    /**
     * failed是带参数的方法，用于需要返回给前端错误信息时候用
     * 参数是两个一个是code一个是msg，如果临时用的时候可以选择这个方法
     * 但是不建议启动该方法，我们应该将code和msg都维护到ResultCode中
     * 因为有static关键字所以是一个静态方法，
     * 可以直接调用Result.failed(100000，"发给用户的消息")
     * 这个方法内部返回的是参数中定义的code和msg
     * 这个方法的返回类型就是Result类型
     */
    public static <T> Result<T> failed(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

}


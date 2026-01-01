package com.yunjivip.cloud.core.model;


import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import lombok.Data;

import java.io.Serializable;

/**
 * API接口返回实体
 *
 * @author: X-TAN
 * @date: 2021-04-30 18:33
 */
@Data
public class Response<T> implements Serializable {

    /**
     * 返回码
     */
    private int code = ResponseStatus.OK.value();

    /**
     * 返回信息
     */
    private String msg = ResponseStatus.OK.reasonZh();

    /**
     * 返回数据
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    public Response() {

    }

    /**
     * 成功返回方法
     *
     * @param <T> 返回数据类型
     * @return 返回实体
     */
    public static <T> Response<T> ok() {
        return new Response<T>();
    }

    /**
     * 成功返回方法
     *
     * @param data 返回数据
     * @param <T>  返回数据类型
     * @return 返回实体
     */
    public static <T> Response<T> ok(T data) {
        Response<T> instance = ok();
        instance.setData(data);
        return instance;
    }


    /**
     * 成功返回方法
     *
     * @param message 成功消息
     * @param <T>     返回数据类型ø
     * @return 返回实体
     */
    public static <T> Response<T> okMessage(String message) {
        Response<T> instance = ok();
        instance.setMsg(message);
        return instance;
    }

    /**
     * 自定义返回信息
     *
     * @param code 返回数据
     * @param msg  返回数据类型
     * @return 返回实体
     */
    public static <T> Response<T> fail(int code, String msg) {
        Response<T> instance = new Response<T>();
        instance.setCode(code);
        instance.setMsg(msg);
        return instance;
    }

    /**
     * 自定义返回信息
     *
     * @param status 返回状态枚举
     * @return 返回实体
     */
    public static <T> Response<T> fail(ResponseStatus status) {
        return fail(status.value(), status.reasonZh());
    }

    /**
     * 自定义返回信息
     *
     * @param status 返回数据
     * @param msg    返回数据类型
     * @return 返回实体
     */
    public static <T> Response<T> fail(ResponseStatus status, String msg) {
        Response<T> instance = fail(status);
        instance.setMsg(msg);
        return instance;
    }

    /**
     * 自定义返回信息
     *
     * @param status 返回数据
     * @param msg    返回数据类型
     * @return 返回实体
     */
    public static <T> Response<T> fail(ResponseStatus status, String msg, T data) {
        Response<T> fail = fail(status, msg);
        fail.setData(data);
        return fail;
    }


    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}

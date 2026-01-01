package com.yunjivip.cloud.starter.provider.newtranx.base;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.text.MessageFormat;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by tim on 17/4/20.
 */
@Setter
@Getter
@XmlRootElement
@ApiModel(value = "Result", description = "结果")
public class RestResult<T> implements Serializable {

    @ApiModelProperty("结果码, 200=成功, 否则失败")
    private Integer code;

    @ApiModelProperty("结果描述")
    private String message;

    @ApiModelProperty("数据信息")
    private T data;

    public T getData() {
        return data;
    }

    public RestResult<T> setData(T data) {
        this.data = data;
        return this;
    }

    public RestResult<T> setMessage(String message) {
        this.message = message;
        return this;
    }

    public RestResult() {

    }

    public RestResult(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public RestResult(Constant.ResultCode resultCode) {
        this.code = resultCode.getCode();
        this.message = resultCode.name();
    }

    public RestResult(Constant.ResultCode resultCode, String message) {
        this.code = resultCode.getCode();
        this.message = message;
    }


    public static <T> RestResult<T> SUCCESS(T data, Object... arguments) {
        RestResult restResult = new RestResult();

        restResult.setCode(Constant.ResultCode.SUCCESS.getCode());
        restResult.setMessage(MessageFormat.format(Constant.ResultCode.SUCCESS.getDesc(), arguments));

        restResult.setData(data);

        return restResult;
    }

    public static <T> RestResult<T> SUCCESS(T data, Constant.ResultCode resultCode, Object... arguments) {
        RestResult restResult = new RestResult();

        restResult.setCode(resultCode.getCode());
        restResult.setMessage(MessageFormat.format(resultCode.getDesc(), arguments));

        restResult.setData(data);

        return restResult;
    }

    public static <T> RestResult<T> SUCCESS(Constant.ResultCode resultCode, Object... arguments) {
        RestResult restResult = new RestResult();

        restResult.setCode(resultCode.getCode());
        restResult.setMessage(MessageFormat.format(resultCode.getDesc(), arguments));

        return restResult;
    }

    public static <T> RestResult<T> ERROR(Constant.ResultCode resultCode, Object... arguments) {
        RestResult restResult = new RestResult();

        restResult.setCode(resultCode.getCode());
        restResult.setMessage(MessageFormat.format(resultCode.getDesc(), arguments));

        return restResult;
    }

    public static <T> RestResult<T> ERROR(int code, String pattern, Object... arguments) {
        RestResult restResult = new RestResult();

        restResult.setCode(code);
        restResult.setMessage(MessageFormat.format(pattern, arguments));

        return restResult;
    }


//
//
//    /**
//     * 构建执行成功返回实例
//     *
//     * @param data
//     * @param <T>
//     * @return
//     */
//    public static <T> RestResult<T> RestResultSuccess(T data) {
//        RestResult restResult = new RestResult();
//
//        restResult.setCode(Constant.ResultCode.SUCCESS.getCode());
//        restResult.setMessage(Constant.ResultCode.SUCCESS.getDesc());
//
//        restResult.setData(data);
//
//        return restResult;
//    }
//
//    public static <T> RestResult<T> RestResultSuccess() {
//        return RestResult.RestResultSuccess(null);
//    }
//
//    /**
//     * 构建执行失败返回实例
//     *
//     * @param resultCode
//     * @param message
//     * @param <T>
//     * @return
//     */
//    public static <T> RestResult<T> RestResultError(Constant.ResultCode resultCode, String message) {
//        RestResult restResult = new RestResult();
//
//        restResult.setCode(resultCode.getCode());
//        restResult.setMessage(message);
//
//        return restResult;
//    }
//
//    public static <T> RestResult<T> RestResultError(String message) {
//        return RestResult.RestResultError(Constant.ResultCode.ERROR, message);
//    }
//
//    public static <T> RestResult<T> RestResultError() {
//        return RestResult.RestResultError(Constant.ResultCode.ERROR, Constant.ResultCode.ERROR.getDesc());
//    }
}

package com.yunjivip.cloud.starter.provider.niu;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/15 16:39
 */
@Getter
@Setter
@ToString
public class ProviderTtResponse {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 不成功返回的错误信息
     */
    private String msg;

    /**
     * 翻译结果
     */
    private String text;

    public static ProviderTtResponse success(String text) {
        ProviderTtResponse response = new ProviderTtResponse();
        response.setSuccess(true);
        response.setText(text);
        return response;
    }

    public static ProviderTtResponse fail(String msg) {
        ProviderTtResponse response = new ProviderTtResponse();
        response.setSuccess(false);
        response.setMsg(msg);
        return response;
    }

}

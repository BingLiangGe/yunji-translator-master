package com.yunjivip.cloud.starter.provider.niu;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/15 16:39
 */
@Getter
@Setter
public class ProviderTtBatchResponse {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 不成功返回的错误信息
     */
    private String msg;

    /**
     * 翻译结果集
     */
    private List<String> texts;

    public static ProviderTtBatchResponse success(List<String> texts) {
        ProviderTtBatchResponse response = new ProviderTtBatchResponse();
        response.setSuccess(true);
        response.setTexts(texts);
        return response;
    }

    public static ProviderTtBatchResponse fail(String msg) {
        ProviderTtBatchResponse response = new ProviderTtBatchResponse();
        response.setSuccess(false);
        response.setMsg(msg);
        return response;
    }

}

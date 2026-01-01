package com.yunjivip.cloud.api.outreach.model.result;

import lombok.Data;

/**
 * 百度返回
 * @author cyr
 * @date 2021/7/21
 */
@Data
public class BaiduResult {
    /**
     * no
     */
    private String corpus_no;
    /**
     * 返回msg 成功success
     */
    private String err_msg;
    /**
     * 错误code
     */
    private Integer err_no;
    /**
     * 结果
     */
    private String result;
}
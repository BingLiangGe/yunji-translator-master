package com.yunjivip.cloud.api.outreach.model;

import lombok.Data;

/**
 * Tt请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-14 09:19
 */
@Data
public class TtRequest {

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 源语言id
     */
    private Integer to;

    /**
     * 需要翻译的文本
     */
    private String text;

    /**
     * sid
     */
    private String sid;

}

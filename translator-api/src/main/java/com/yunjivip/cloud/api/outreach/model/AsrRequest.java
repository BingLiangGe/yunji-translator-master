package com.yunjivip.cloud.api.outreach.model;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ASR请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AsrRequest extends BaseRequest{
    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 动作标记
     */
    private String flag;

    /**
     * 是否开启动态修正
     */
    private Boolean dc = false;

    /**
     * 请求动作
     */
    private String action;

    /**
     * 请求唯一标记
     */
    private String seq;

    /**
     * sid
     */
    private String sid;

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}

package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import lombok.Getter;
import lombok.Setter;


/**
 * Ts响应结果
 * <p>
 * Created by mike on 2025/05/14
 *
 * @see BaseResponse
 */
@Getter
@Setter
public class TsResponse extends BaseResponse {

    /**
     * 源语言id
     */
    @JSONField(serialize = false)
    private Integer from;

    /**
     * 目标语言id
     */
    @JSONField(serialize = false)
    private Integer to;

    /**
     * 返回识别的结果
     */
    private String text;

    /**
     * 返回ttsUrl
     */
    private String url;

    /**
     * 源文本内容
     */
    @JSONField(serialize = false)
    private String sourcesText;

    /**
     * 步骤
     */
    private TranslationModeEnum step;

    public TsResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        this.from = null;
        this.to = null;
        this.text = null;
        this.url = null;
        this.sourcesText = null;
        return this;
    }

    public TtResponse toTtResponse() {
        TtResponse response = TtResponse.init(getSeq(), getFrom(), getTo(), getSid(), getSourcesText());
        response.setText(getText());
        return response;
    }

    public TtsResponse toTtsResponse() {
        TtsResponse response = TtsResponse.init(getSeq(), getTo(), getSid(), getText());
        response.setUrl(getUrl());
        return response;
    }
}

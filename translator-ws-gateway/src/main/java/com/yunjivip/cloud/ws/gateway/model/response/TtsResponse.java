package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Tts结果返回
 *
 * @author: X-TAN
 * @date: 2021-05-19 16:05
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TtsResponse extends BaseResponse implements Serializable {

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 返回识别的结果
     */
    private String url;

    /**
     * 需要合成音频的文本内容
     */
    @JSONField(serialize = false)
    private String text;

    private TtsResponse() {
        super();
    }

    /**
     * 初始化TTS返回对象
     *
     * @param seq
     * @param to
     * @return
     */
    public static TtsResponse init(String seq, Integer to, String sid, String text) {
        TtsResponse response = new TtsResponse();
        response.setAction(WsApiCodeEnum.TTS);
        response.setSeq(seq);
        response.setSid(sid);
        response.setTo(to);
        response.setText(text);
        return response;
    }

    public TtsResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    public TtsResponse success(String url) {
        this.url = url;
        return this;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}

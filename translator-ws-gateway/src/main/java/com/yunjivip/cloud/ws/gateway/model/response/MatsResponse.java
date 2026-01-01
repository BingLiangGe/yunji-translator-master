package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Ats结果返回
 *
 * @author: X-TAN
 * @date: 2021-05-10 18:24
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MatsResponse extends BaseResponse implements Serializable {

    private String mergerId;

    /**
     * 返回的文本结果
     */
    private String text;

    /**
     * 返回ttsUrl
     */
    private String url;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 源语言id
     */
    private Integer to;

    /**
     * 步骤
     */
    private TranslationModeEnum step;

    /**
     * 是否为最后一次的返回
     */
    private Boolean isLast;

    /**
     * tt源语言文本内容
     */
    @JSONField(serialize = false)
    private String ttSourcesText;

    /**
     * tts源语言文本内容
     */
    @JSONField(serialize = false)
    private String ttsText;

    private MatsResponse() {
        super();
    }

    /**
     * 初始化ASR返回对象
     *
     * @param seq
     * @return
     */
    public static MatsResponse init(String seq, String sid, String mergerId) {
        MatsResponse response = new MatsResponse();
        response.setAction(WsApiCodeEnum.MATS);
        response.setSeq(seq);
        response.setSid(sid);
        response.setMergerId(mergerId);
        return response;
    }

    public MatsResponse toAsrResponse(Integer from, boolean isLast, String text) {
        this.text = text;
        this.from = from;
        this.isLast = isLast;
        this.ttSourcesText = text;
        this.step = TranslationModeEnum.ASR;
        return this;
    }

    public MatsResponse toTtResponse(Integer from, Integer to, String text) {
        clear();
        this.text = text;
        this.ttsText = text;
        this.from = from;
        this.to = to;
        this.step = TranslationModeEnum.TT;
        return this;
    }

    public MatsResponse toTtsResponse(Integer to, String url) {
        clear();
        this.to = to;
        this.url = url;
        this.step = TranslationModeEnum.TTS;
        return this;
    }

    public MatsResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    private void clear() {
        this.text = null;
        this.url = null;
        this.to = null;
        this.from = null;
        this.step = null;
        this.isLast = null;
    }


    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}

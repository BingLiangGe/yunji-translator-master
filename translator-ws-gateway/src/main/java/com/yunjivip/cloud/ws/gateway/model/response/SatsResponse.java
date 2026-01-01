package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import lombok.Data;

import java.math.BigInteger;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Data
public class SatsResponse extends BaseResponse{

    /**
     * 返回的文本结果
     */
    private String text;

    /**
     * 返回的目标文本结果
     */
    private String toText;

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
     * 请求标识
     */
    private String sid;

    /**
     * ASR 一句话唯一标识
     */
    private String asrSid;

    /**
     * 是否为最后一次的返回
     */
    private Boolean isLast;

    /**
     * 识别持续时间
     */
    private BigInteger duration;

    /**
     * 识别偏移量
     */
    private BigInteger offset;

    /**
     * 是否未识别到结果
     */
    private Boolean noMatch;

    /**
     * 说话人ID
     */
    private String speakerId;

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

    private SatsResponse() {
        super();
    }

    /**
     * 初始化ASR返回对象
     *
     * @param seq
     * @return
     */
    public static SatsResponse init(String seq, String sid) {
        SatsResponse response = new SatsResponse();
        response.setAction(WsApiCodeEnum.SATS);
        response.setSeq(seq);
        response.setSid(sid);
        return response;
    }

    public SatsResponse toAsrResponse(MessageInfo messageInfo) {
        clear();
        this.text = messageInfo.getData();
        this.from = messageInfo.getLangId();
        this.asrSid = messageInfo.getAsrSid();
        this.isLast = messageInfo.isLast();
        this.duration = messageInfo.getDuration();
        this.offset = messageInfo.getOffset();
        this.noMatch = messageInfo.getNoMatch();
        this.speakerId = messageInfo.getSpeakerId();
        this.ttSourcesText = text;
        this.step = TranslationModeEnum.ASR;
        return this;
    }

    public SatsResponse toTtResponse(Integer from, Integer to, String text) {
        clear();
        this.text = text;
        this.ttsText = text;
        this.from = from;
        this.to = to;
        this.step = TranslationModeEnum.TT;
        return this;
    }

    public SatsResponse toTtsResponse(Integer to, String url) {
        clear();
        this.to = to;
        this.url = url;
        this.step = TranslationModeEnum.TTS;
        return this;
    }

    public SatsResponse fail(ResponseStatus status) {
        clear();
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    public void clear() {
        this.setCode(ResponseStatus.OK.value());
        this.setMsg(ResponseStatus.OK.reasonZh());
        this.text = null;
        this.url = null;
        this.to = null;
        this.from = null;
        this.step = null;
        this.isLast = null;
        this.duration = null;
        this.offset = null;
        this.noMatch = null;
        this.speakerId = null;
    }


    public String toJSONString() {
        return JSON.toJSONString(this);
    }
}

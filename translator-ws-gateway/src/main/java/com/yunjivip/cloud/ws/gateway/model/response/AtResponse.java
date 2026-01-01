package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


/**
 * At结果返回
 * <p>
 * Created by mike on 2025/03/21
 *
 * @see BaseResponse
 * @see Serializable
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AtResponse extends BaseResponse implements Serializable {

    /**
     * 返回的文本结果
     */
    private String text;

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
     * 一句话标识
     */
    private String sid;
    /**
     * ASR 一句话标识
     */
    private String asrSid;

    /**
     * 是否为最后一次的返回
     */
    private Boolean isLast;

    /**
     * tt源语言文本内容
     */
    @JSONField(serialize = false)
    private String ttSourcesText;

    private AtResponse() {
        super();
    }

    /**
     * 初始化ASR返回对象
     *
     * @param seq
     * @return
     */
    public static AtResponse init(String seq, String sid) {
        AtResponse response = new AtResponse();
        response.setAction(WsApiCodeEnum.AT);
        response.setSeq(seq);
        response.setSid(sid);
        return response;
    }

    public AtResponse toAsrResponse(MessageInfo messageInfo) {
        clear();
        this.text = messageInfo.getData();
        this.from = messageInfo.getLangId();
        this.to = messageInfo.getTargetLangId();
        this.asrSid = messageInfo.getAsrSid();
        this.isLast = messageInfo.isLast();
        this.ttSourcesText = text;
        this.step = TranslationModeEnum.ASR;
        return this;
    }

    public AtResponse toTtResponse(Integer from, Integer to, String text) {
        clear();
        this.text = text;
        this.from = from;
        this.to = to;
        this.step = TranslationModeEnum.TT;
        return this;
    }

    public AtResponse fail(ResponseStatus status) {
        clear();
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    private void clear() {
        this.setCode(ResponseStatus.OK.value());
        this.setMsg(ResponseStatus.OK.reasonZh());
        this.text = null;
        this.to = null;
        this.from = null;
        this.step = null;
        this.isLast = null;
        this.ttSourcesText = null;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}

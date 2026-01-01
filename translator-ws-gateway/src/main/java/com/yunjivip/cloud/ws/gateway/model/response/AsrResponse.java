package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Asr结果返回
 *
 * @author: X-TAN
 * @date: 2021-05-10 18:24
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AsrResponse extends BaseResponse implements Serializable {

    /**
     * 返回识别的结果
     */
    private String text;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 识别语言ID
     */
    private Integer resultLangId;

    /**
     * 是否为最后一次的返回
     */
    private Boolean isLast = true;

    private AsrResponse() {
        super();
    }

    /**
     * 初始化ASR返回对象
     */
    public static AsrResponse init(String seq, String sid, Integer from, TranslatorNameEnum translator) {
        AsrResponse response = new AsrResponse();
        response.setAction(WsApiCodeEnum.ASR);
        response.setSeq(seq);
        response.setSid(sid);
        response.setFrom(from);
        return response;
    }


    public AsrResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    public AsrResponse success(String text, boolean isLast, Integer resultLangId) {
        this.text = text;
        this.isLast = isLast;
        this.resultLangId = resultLangId;
        return this;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }


    public static AsrResponse failAsr(ResponseStatus status) {
        AsrResponse response = new AsrResponse();
        response.setAction(WsApiCodeEnum.ASR);
        response.setFrom(0);
        response.setCode(status.value());
        response.setMsg(status.reasonZh());
        return response;
    }

    /**
     * 返回错误消息
     */
    public static String fail(int code, String msg, String message) {
        JSONObject jsonObject = JSON.parseObject(message);
        jsonObject.put("code", code);
        jsonObject.put("msg", msg);
        return jsonObject.toJSONString();
    }

    /**
     * 返回错误消息
     */
    public static String fail(ResponseStatus status, String message) {
        JSONObject jsonObject = JSON.parseObject(message);
        jsonObject.put("code", status.value());
        jsonObject.put("msg", status.reasonZh());
        return jsonObject.toJSONString();
    }
}

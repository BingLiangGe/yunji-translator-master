package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVTResultDto;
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
public class VTResponse extends BaseResponse implements Serializable {

    /**
     * 返回识别的结果
     */
    private MicrosoftVTResultDto result;

    private Integer from;

    private Integer to;

    private Boolean isLast = true;

    private String seq;

    private String data;
    private String transData;
    /**
     * 步骤
     */
    private TranslationModeEnum step = TranslationModeEnum.VT;

    private VTResponse() {
        super();
    }

    /**
     * 初始化ASR返回对象
     */
    public static VTResponse init(String seq, String sid, Integer from, Integer to) {
        VTResponse response = new VTResponse();
        response.setAction(WsApiCodeEnum.VT);
        response.setSeq(seq);
        response.setSid(sid);
        response.setFrom(from);
        response.setTo(to);
        return response;
    }


    public VTResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    public VTResponse success(MicrosoftVTResultDto result, boolean isLast) {
        this.result = result;
        this.isLast = isLast;
        return this;
    }

    public static VTResponse ttsResponse(String sid, Integer to, String url) {
        VTResponse response = new VTResponse();
        MicrosoftVTResultDto resultDto = new MicrosoftVTResultDto();
        resultDto.setSid(sid);
        resultDto.setTranslationLangId(to);
        resultDto.setUrl(url);
        response.setStep(TranslationModeEnum.TTS);
        response.setResult(resultDto);
        return response;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

    public static String fail(int code, String msg, BaseRequest request) {
        JSONObject jsonObject = JSON.parseObject(request.toJSONString());
        jsonObject.put("code", code);
        jsonObject.put("msg", msg);
        return jsonObject.toJSONString();
    }

    public static String fail(ResponseStatus status, BaseRequest request) {
        JSONObject jsonObject = JSON.parseObject(request.toJSONString());
        jsonObject.put("code", status.value());
        jsonObject.put("msg", status.reasonZh());
        return jsonObject.toJSONString();
    }
}

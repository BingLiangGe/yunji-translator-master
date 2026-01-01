package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Tt结果返回
 *
 * @author: X-TAN
 * @date: 2021-05-14 09:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TtResponse extends BaseResponse implements Serializable {

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 返回识别的结果
     */
    private String text;

    /**
     * 源文本内容
     */
    @JSONField(serialize = false)
    private String sourcesText;

    private TtResponse() {
        super();
    }

    /**
     * 初始化TT返回对象
     *
     * @param seq
     * @param from
     * @return
     */
    public static TtResponse init(String seq, Integer from, Integer to, String sid, String sourcesText) {
        TtResponse response = new TtResponse();
        response.setAction(WsApiCodeEnum.TT);
        response.setSeq(seq);
        response.setFrom(from);
        response.setTo(to);
        response.setSourcesText(sourcesText);
        response.setSid(sid);
        return response;
    }

    public TtResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    public TtResponse success(String text) {
        this.text = text;
        return this;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}

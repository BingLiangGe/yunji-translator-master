package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.ws.gateway.model.response.TtResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Tt请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-14 09:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TtRequest extends BaseRequest {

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


    public TtResponse toResponse(String sid) {
        this.setSid(sid);
        return TtResponse.init(this.getSeq(), this.from, this.to, sid, this.text);
    }

}

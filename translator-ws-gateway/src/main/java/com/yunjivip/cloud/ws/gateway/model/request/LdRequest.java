package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.ws.gateway.model.response.LdResponse;
import lombok.Data;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/7/15
 */
@Data
public class LdRequest extends BaseRequest {

    /**
     * 源语言ID
     */
    private Integer from;

    /**
     * 目标语言ID
     */
    private Integer to;

    /**
     * 文本内容
     */
    private List<String> textlist;

    public LdResponse toResponse() {
        return LdResponse.init(this.getSid(), this.getSeq());
    }
}

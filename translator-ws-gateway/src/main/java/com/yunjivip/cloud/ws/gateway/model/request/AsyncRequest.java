package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ASR请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AsyncRequest extends BaseRequest {
    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 是否开启动态修正
     */
    private Boolean dc = false;

    /**
     * 音频内容
     */
    private byte[] bytes;

    public AsrResponse toResponse(String sid, TranslatorNameEnum translator) {
        this.setSid(sid);
        return AsrResponse.init(this.getSeq(), sid, this.from, translator);
    }
}

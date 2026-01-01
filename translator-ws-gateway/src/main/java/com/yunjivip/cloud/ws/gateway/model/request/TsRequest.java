package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.response.TsResponse;
import lombok.Getter;
import lombok.Setter;


/**
 * Ts请求参数
 * <p>
 * Created by mike on 2025/05/14
 *
 * @see BaseRequest
 */
@Getter
@Setter
public class TsRequest extends BaseRequest {

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 需要翻译的文本
     */
    private String text;

    /**
     * 需要返回的tts音频文件格式（默认或MP3/WAV）
     */
    private String ttsFormat;

    /**
     * 声音：0:系统默认 1男声 2:女声音 3:自定义声音
     */
    private Integer sound = 0;

    /**
     * 是否异步分步响应
     */
    private boolean async;

    public TsResponse toResponse(String sid) {
        this.setSid(sid);
        TsResponse response = new TsResponse();
        response.setAction(WsApiCodeEnum.TS);
        response.setSeq(getSeq());
        response.setSourcesText(getText());
        response.setSid(sid);
        response.setFrom(getFrom());
        response.setTo(getTo());
        return response;
    }
}

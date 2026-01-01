package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.ws.gateway.model.response.TtsResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Tts请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-19 16:04
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TtsRequest extends BaseRequest {

    /**
     * 源语言id
     */
    private Integer to;

    /**
     * 需要返回的tts音频文件格式（默认或MP3/WAV）
     */
    private String ttsFormat;

    /**
     * 需要语音合成的文本
     */
    private String text;

    /**
     * 声音：0:系统默认 1男声 2:女声音 3:自定义声音
     */
    private Integer sound = 0;


    public TtsResponse toResponse(String sid) {
        this.setSid(sid);
        return TtsResponse.init(this.getSeq(), this.to, sid, this.text);
    }

}

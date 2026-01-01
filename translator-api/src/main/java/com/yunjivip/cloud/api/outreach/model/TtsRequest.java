package com.yunjivip.cloud.api.outreach.model;

import lombok.Builder;
import lombok.Data;

/**
 * TtsRequest tts请求
 * <p>
 * Created by mike on 2025/04/20
 */
@Data
@Builder
public class TtsRequest {

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 需要翻译的文本
     */
    private String text;

    /**
     * tts格式
     */
    private String ttsFormat;

    /**
     * 声音：0:系统默认 1:女声音 2:男声
     */
    private Integer sound;

    /**
     * sid
     */
    private String sid;
}

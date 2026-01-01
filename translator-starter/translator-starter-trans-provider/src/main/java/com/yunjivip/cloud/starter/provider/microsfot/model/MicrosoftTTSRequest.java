package com.yunjivip.cloud.starter.provider.microsfot.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
@Builder
public class MicrosoftTTSRequest implements Serializable {

    /**
     * 文本内容
     */
    private String text;

    /**
     * 语言code
     */
    private String languageCode;

    /**
     * 音频声音
     */
    private String gender;

    /**
     * 音频名称
     */
    private String voiceName;

    /**
     * 声音配置ID（个人声音克隆）
     */
    private String speakerProfileId;

    /**
     * 是否为并发场景
     */
    @Builder.Default
    private boolean concurrency = true;
}

package com.yunjivip.cloud.starter.provider.baidu.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class BaiDuTTSRequest implements Serializable {

    /**
     * 登录token
     */
    private final String token;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 语言code
     */
    private final String languageCode;

    /**
     * 地址
     */
    private final String host;

    /**
     * 基础音库: {度小宇=1，度小美=0，度逍遥=3，度丫丫=4} | 精品音库: {度博文=106，度小童=110，度小萌=111，度米朵=103，度小娇=5}
     */
    private final Integer per;

//    /**
//     * 3为mp3格式(默认)； 4为pcm-16k；5为pcm-8k；6为wav（内容同pcm-16k）;
//     */
//    private final Integer aue;

//    /**
//     * 语速，取值0-15，默认为5中语速
//     */
//    private final Integer spd;
//
//    /**
//     * 音调，取值0-15，默认为5中语调
//     */
//    private final Integer pit;
//
//    /**
//     * 音量，取值0-15，默认为5中音量
//     */
//    private final Integer vol;
}

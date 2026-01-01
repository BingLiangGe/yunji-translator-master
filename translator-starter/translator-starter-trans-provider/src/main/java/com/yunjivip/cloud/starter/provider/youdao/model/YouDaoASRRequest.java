package com.yunjivip.cloud.starter.provider.youdao.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class YouDaoASRRequest implements Serializable {

    private final String appKey;

    private final String subscriptionKey;
    /**
     * 要翻译的音频文件的Base64编码字符串	True	必须是Base64编码
     */
    private final String voice;

    /**
     * 支持语言code
     */
    private final String languageCode;

    /**
     * 访问地址
     */
    private final String host;


    //private String signType = "v2";    //text	签名版本	True	v2
    //private String format = "wav";        //text	语音文件的格式，wav	true	wav
    //private String rate = "16000";        //text	采样率， 推荐 16000 采用率	true	16000
    //private String channel = "1";        //text	声道数， 仅支持单声道，请填写固定值1	true	1
    //private String type = "1";

}

package com.yunjivip.cloud.starter.provider.youdao.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class YouDaoTTSRequest implements Serializable {

    private final String appKey;

    private final String subscriptionKey;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 该文本的语言code
     */
    private final String languageCode;

    /**
     * 地址
     */
    private final String host;

    //翻译结果发音选择，0为女声，1为男声，默认为女声0, false
    private final Integer gender;

    //private String salt;

    //true通过md5(appKey+q+salt+密钥)生成
    //private String sign;

    //语音文件的格式， 目前只支持wav，不区分大小写,false
    //private String format = "wav";
}

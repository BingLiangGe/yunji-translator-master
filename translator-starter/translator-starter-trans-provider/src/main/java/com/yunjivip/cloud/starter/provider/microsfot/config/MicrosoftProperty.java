package com.yunjivip.cloud.starter.provider.microsfot.config;

import lombok.Data;

/**
 * @Title: 百度配置参数实体
 * @Author: X-TAN
 * @Date: 2020/7/17 17:27
 */
@Data
public class MicrosoftProperty {
    public final static String region = "eastasia";
    public final static String authHost = "https://" + region + ".api.cognitive.microsoft.com/sts/v1.0/issueToken";
    public final static String ttsHost = "https://" + region + ".tts.speech.microsoft.com/cognitiveservices/v1";
    public final static String ttHost = "https://api.cognitive.microsofttranslator.com/translate";
    public final static String asrHost = "https://" + region + ".stt.speech.microsoft.com/speech/recognition/conversation/cognitiveservices/v1";
    public final static String ldHost = "https://" + region + ".api.cognitive.microsoft.com/language/:analyze-text?api-version=2022-05-01";
    public static String secretKey = "b4feee7b4a524749b5c2699ff089b5e1";
    public static String ttSecretKey = "b4feee7b4a524749b5c2699ff089b5e1";

//    @Value("625971e97fe84f0a8d0c8d4e56096672")
//    private String secretKey;
//    @Value("625971e97fe84f0a8d0c8d4e56096672")
//    private String ttSecretKey;
}

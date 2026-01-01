package com.yunjivip.cloud.starter.provider.ibm;

import com.ibm.cloud.sdk.core.http.HttpConfigOptions;
import com.ibm.cloud.sdk.core.http.Response;
import com.ibm.cloud.sdk.core.security.BearerTokenAuthenticator;
import com.ibm.watson.language_translator.v3.LanguageTranslator;
import com.ibm.watson.language_translator.v3.model.TranslateOptions;
import com.ibm.watson.language_translator.v3.model.TranslationResult;
import com.ibm.watson.speech_to_text.v1.SpeechToText;
import com.ibm.watson.speech_to_text.v1.model.RecognizeOptions;
import com.ibm.watson.speech_to_text.v1.model.SpeechRecognitionAlternative;
import com.ibm.watson.speech_to_text.v1.model.SpeechRecognitionResult;
import com.ibm.watson.speech_to_text.v1.model.SpeechRecognitionResults;
import com.yunjivip.cloud.core.annotation.TransMonitorLog;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author snh
 * @description: TODO
 * @date 2021/11/26
 */
@Slf4j
@Component
public class IBMServer {


    /**
     *
     * @param token
     * @param serviceUrl
     * @param languageCode
     * @param audioFormat
     * @return
     */
    @SneakyThrows
    public String voiceToText(String token, String serviceUrl, String languageCode,byte[] audio,AudioFormatEnum audioFormat){
        log.info("IBM短语音识别, languageCode：{}, audioFormat：{}",languageCode,audioFormat.getValue());
        ByteArrayInputStream inputStream = new ByteArrayInputStream(audio);
        try {
            /*IamAuthenticator authenticator = new IamAuthenticator(apiKey);
            authenticator.setDisableSSLVerification(true);*/
            BearerTokenAuthenticator authenticator=new BearerTokenAuthenticator(token);
            SpeechToText speech = new SpeechToText(authenticator);
            speech.setServiceUrl(serviceUrl);
            speech.configureClient(new HttpConfigOptions.Builder()
                    .disableSslVerification(true)
                    .build());
            speech.setDefaultHeaders(getDefaultMap());
            RecognizeOptions recognizeOptions = new RecognizeOptions.Builder()
                    .audio(inputStream)
                    .model(languageCode)
                    //低延迟。貌似会影响识别准确度
//                    .lowLatency(true)
                    //智能模式，目前只支持英文、日文
//                    .smartFormatting(true)
                    //脏话过滤器
//                    .profanityFilter(true)
                    //音频灵敏度检测
//                    .speechDetectorSensitivity(0.7f)
                    //抑制背景音频
//                    .backgroundAudioSuppression(0.6f)
                    //沉默3秒才断句
//                    .endOfPhraseSilenceTime(1.0)
                    .contentType(AudioFormatEnum.OPUS_OGG.equals(audioFormat) ? "audio/ogg;codecs=vorbis;rate=16000;" : "audio/wav;rate=16000;")
                    .build();
            //创建同步识别
            Response<SpeechRecognitionResults> execute = speech.recognize(recognizeOptions).execute();
            log.info("IBM语音识别返回信息：{}",execute);
            int statusCode = execute.getStatusCode();
            if (statusCode != 200) {
                log.error("IBM短语音识别失败：{}",execute.getStatusMessage());
                return null;
            }
            SpeechRecognitionResult speechRecognitionResult = execute.getResult().getResults().get(0);
            if(speechRecognitionResult!=null){
                SpeechRecognitionAlternative alternative = speechRecognitionResult.getAlternatives().get(0);
                return alternative.getTranscript();
            }
        }catch (Exception e){
            log.error("IBM短语音识别失败：{}",e.getMessage());
            return null;
        }finally {
            inputStream.close();
        }
        return null;
    }

    /**
     * IBM 翻译
     * @param token         请求token
     * @param serviceUrl    服务URL
     * @param version       版本
     * @param source
     * @param target
     * @param text
     * @return
     */
    public String translator(String token,String serviceUrl,String version,String source,String target,String text){
        try {
            BearerTokenAuthenticator authenticator = new BearerTokenAuthenticator(token);
            LanguageTranslator translator = new LanguageTranslator(version, authenticator);
            translator.setServiceUrl(serviceUrl);
            TranslateOptions options = new TranslateOptions.Builder()
                    .text(Arrays.asList(text))
                    .source(source)
                    .target(target)
                    .build();
            Response<TranslationResult> execute = translator.translate(options).execute();
            int statusCode = execute.getStatusCode();
            if(statusCode!=200){
                log.error("IBM文本翻译失败：{}",execute.getStatusMessage());
                return null;
            }
            return execute.getResult().getTranslations().get(0).getTranslation();
        }catch (Exception e){
            log.error("IBM文本翻译失败：{}",e.getMessage());
        }
        return null;
    }

    public Map<String,String> getDefaultMap(){
        Map<String,String> map=new HashMap<>();
        map.put("X-Watson-Learning-Opt-Out","true");
        return map;
    }


    public static void main(String[] args) {
        String host="https://api.kr-seo.language-translator.watson.cloud.ibm.com/instances/d0223f43-08fe-4ef4-9cf2-3ba95f542a0e";
        String version="2018-05-01";
        String apiKey="8NCykIcXJbcljKsCkIMXlWpZk3v0eaEZdl59IL7qh2mF";
//        IamAuthenticator authenticator=new IamAuthenticator(apiKey);
//        authenticator.setDisableSSLVerification(true);
//        IamToken iamToken = authenticator.requestToken();
//        String accessToken = iamToken.getAccessToken();
//        System.out.println(accessToken);
        IBMServer ibmServer = new IBMServer();
        long start = System.currentTimeMillis();
        String text="The weather is fine today, I want to go to Beijing. By the way, take a look at the Great Wall, and then go to eat Peking Duck.";
        String translator = ibmServer.translator("eyJraWQiOiIyMDIxMTExNzA4MjAiLCJhbGciOiJSUzI1NiJ9.eyJpYW1faWQiOiJpYW0tU2VydmljZUlkLTc1MjQyM2FiLWZjNDYtNDFlNS1iOGMyLWE3OGYwYzM3M2NjNSIsImlkIjoiaWFtLVNlcnZpY2VJZC03NTI0MjNhYi1mYzQ2LTQxZTUtYjhjMi1hNzhmMGMzNzNjYzUiLCJyZWFsbWlkIjoiaWFtIiwianRpIjoiNmU5ZWU0ODMtNmQ4ZS00NmVkLWI3MWUtZTVjYzk3YTE4YmQyIiwiaWRlbnRpZmllciI6IlNlcnZpY2VJZC03NTI0MjNhYi1mYzQ2LTQxZTUtYjhjMi1hNzhmMGMzNzNjYzUiLCJuYW1lIjoiQXV0by1nZW5lcmF0ZWQgc2VydmljZSBjcmVkZW50aWFscyIsInN1YiI6IlNlcnZpY2VJZC03NTI0MjNhYi1mYzQ2LTQxZTUtYjhjMi1hNzhmMGMzNzNjYzUiLCJzdWJfdHlwZSI6IlNlcnZpY2VJZCIsInVuaXF1ZV9pbnN0YW5jZV9jcm5zIjpbImNybjp2MTpibHVlbWl4OnB1YmxpYzpsYW5ndWFnZS10cmFuc2xhdG9yOmtyLXNlbzphLzczMTgxZjgyNmE5ZDQ5NjNhZTg1MDI5NGJlZmQzNGVmOmQwMjIzZjQzLTA4ZmUtNGVmNC05Y2YyLTNiYTk1ZjU0MmEwZTo6Il0sImF1dGhuIjp7InN1YiI6IlNlcnZpY2VJZC03NTI0MjNhYi1mYzQ2LTQxZTUtYjhjMi1hNzhmMGMzNzNjYzUiLCJpYW1faWQiOiJpYW0tU2VydmljZUlkLTc1MjQyM2FiLWZjNDYtNDFlNS1iOGMyLWE3OGYwYzM3M2NjNSIsInN1Yl90eXBlIjoiU2VydmljZUlkIiwibmFtZSI6IkF1dG8tZ2VuZXJhdGVkIHNlcnZpY2UgY3JlZGVudGlhbHMifSwiYWNjb3VudCI6eyJib3VuZGFyeSI6Imdsb2JhbCIsInZhbGlkIjp0cnVlLCJic3MiOiI3MzE4MWY4MjZhOWQ0OTYzYWU4NTAyOTRiZWZkMzRlZiIsImZyb3plbiI6dHJ1ZX0sImlhdCI6MTYzODM0NzA1MCwiZXhwIjoxNjM4MzUwNjUwLCJpc3MiOiJodHRwczovL2lhbS5jbG91ZC5pYm0uY29tL2lkZW50aXR5IiwiZ3JhbnRfdHlwZSI6InVybjppYm06cGFyYW1zOm9hdXRoOmdyYW50LXR5cGU6YXBpa2V5Iiwic2NvcGUiOiJpYm0gb3BlbmlkIiwiY2xpZW50X2lkIjoiZGVmYXVsdCIsImFjciI6MSwiYW1yIjpbInB3ZCJdfQ.qF42wuBNyBSw3PpqRFHZGVWE8Dj8SwHirRhPs8BdoyddxrdeSrTJoux3tYbsmiWepfdzHnI0JD6tlpfnQ8RNRygarZEQDXbkrk18_xI3ytOC7ml6yAF4BVQRNIF7vAyX19L2uvOvDPp1pC8xJq7yfRa9BzAKCiL5u6bJwK8nsY70mCkueqeecugyAeKJZOd6M74sRZQ386Bvbr5I8YcyjQzMkQTV5tl31Guv2ux1CQftnAhNPJw2ia-Ge-UwdWJUE2aIJt837bfjkQ10hUhfpmkjOX9gHDDpuWhKfGEhLREC5zZPPRLHfuffHtQSdK2ANyge4jq7gKRAlOKUCBtVzg", host, version, "en", "zh", text);
        long end=System.currentTimeMillis();
        System.out.println(translator);
        System.out.println(String.format("总共耗时：%s/ms",(end-start)));
    }

}

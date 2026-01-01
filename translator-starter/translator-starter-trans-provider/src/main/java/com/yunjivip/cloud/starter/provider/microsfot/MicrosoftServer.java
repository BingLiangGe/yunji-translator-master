package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.microsoft.cognitiveservices.speech.SpeechConfig;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisOutputFormat;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisResult;
import com.microsoft.cognitiveservices.speech.SpeechSynthesizer;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTRequest;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTResponse;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTSRequest;
import com.yunjivip.cloud.starter.provider.microsfot.utils.AudioOutputFormat;
import com.yunjivip.cloud.starter.provider.microsfot.utils.HttpUrlUtil;
import com.yunjivip.cloud.starter.provider.microsfot.utils.XmlDom;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 微软翻译工具类
 */
@Slf4j
@Component
public class MicrosoftServer implements ApplicationContextAware {

    public static Multimap<String, Integer> LANGUAGE_CODE_MAP = ArrayListMultimap.create();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        StringRedisTemplate redisTemplate = applicationContext.getBeanProvider(StringRedisTemplate.class).getIfAvailable();
        if (redisTemplate != null) {
            List<Object> list = redisTemplate.opsForHash().values(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.MICROSOFT));
            list.stream().map(it -> {
                        if (it instanceof String) {
                            return JSON.parseObject((String) it);
                        }
                        return (JSONObject) JSON.toJSON(it);
                    }).forEach(it -> {
                        if (it.getBooleanValue("ttEnabled")) {
                            LANGUAGE_CODE_MAP.put(it.getString("languageCode").toLowerCase(), it.getInteger("langId"));
                        }
                    });
            log.info("==> 微软翻译工具类初始化加载语言code成功, size:{}", LANGUAGE_CODE_MAP.size());
        }
    }

    /**
     * @Author ethon
     * @Description 获取token
     * @Date 2023/10/9  4:34 PM
     **/
    public static String getTestAccessToken(String subscriptionKey) {
        return OkUtil.instance(MicrosoftProperty.authHost).method(HttpMethod.POST)
                .header("Ocp-Apim-Subscription-Key", subscriptionKey)
                .header("Content-type", "application/x-www-form-urlencoded")
                .header("Content-Length", "0").execute();
    }


    /**
     * @Author ethon
     * @Description 文本翻译成文本
     * @Date 2023/10/9  4:34 PM
     **/
    public String textToText(MicrosoftTTRequest request) {
        MicrosoftTTResponse response = ttNew(request);
        return Optional.ofNullable(response).map(MicrosoftTTResponse::getSimpleResult)
                .map(MicrosoftTTResponse.SimpleResult::getText).orElse(null);
    }

    /**
     * @Author ethon
     * @Description 文本翻译成音频
     * @Date 2023/10/9  4:35 PM
     **/
    public byte[] textToVoice(String accessToken, MicrosoftTTSRequest request) {
        long start = System.currentTimeMillis();
        try {
            String body = XmlDom.createDom(request.getLanguageCode(), request.getGender(), request.getVoiceName(), request.getText());
            byte[] bytes = body.getBytes();
            String outputFormat = AudioOutputFormat.Riff24Khz16BitMonoPcm;
            return OkUtil.instance(MicrosoftProperty.ttsHost).method(HttpMethod.POST)
                    .contentType("application/ssml+xml").header("Accept", "*/*")
                    .header("X-Microsoft-OutputFormat", outputFormat)
                    .header("Authorization", "Bearer " + accessToken)
                    .header("content-length", String.valueOf(bytes.length))
                    .body(bytes).executeBytes();
        } finally {
            log.info("==> 【微软TTS】耗时：{} ms, 字数: {}", System.currentTimeMillis() - start, request.getText().length());
        }
    }

    /**
     * @Author ethon
     * @Description 文本翻译成文本
     * @Date 2023/10/9  4:34 PM
     **/
    public MicrosoftTTResponse ttNew(MicrosoftTTRequest request) {
        long start = System.currentTimeMillis();
        List<String> texts = request.getTexts();
        try {
            String subscriptionKey = MicrosoftProperty.ttSecretKey;
            Map<String, String> params = new HashMap<>();
            params.put("api-version", "3.0");
            if (request.getSourcesLanguageCode() != null) {
                params.put("from", request.getSourcesLanguageCode());
            }
            params.put("to", request.getTargetLanguageCode());
            String ttUrl = HttpUrlUtil.getUrlWithQueryString(MicrosoftProperty.ttHost, params);
            List<JSONObject> listData = texts.stream()
                    .map(text -> new JSONObject().fluentPut("Text", text))
                    .collect(Collectors.toList());
            String result = OkUtil.instance(ttUrl).method(HttpMethod.POST)
                    .header("Ocp-Apim-Subscription-Key", subscriptionKey)
                    .jsonPost(listData).execute();
            log.info("文本翻译成文本响应, result:{}", result);
            List<MicrosoftTTResponse.Result> results = JSON.parseArray(result, MicrosoftTTResponse.Result.class);
            return new MicrosoftTTResponse(results);
        } catch(Exception e) {
            log.error("文本翻译成文本异常,参数:{}", JSON.toJSONString(request), e);
            return null;
        } finally {
            log.info("==> 【微软TT】耗时：{} ms, 字数: {}", System.currentTimeMillis() - start,
                    texts.stream().map(String::length).reduce(0, Integer::sum));
        }
    }

    public byte[] ttsNew(String sid, MicrosoftTTSRequest request) {
        log.info("==》 微软TTS合成，request:{}", JSON.toJSONString(request));
        return MicrosoftTts.getInstance(request.getSpeakerProfileId() != null)
                .synthesis(sid, request.getText(), request.getSpeakerProfileId(), request.getVoiceName(), request.getLanguageCode());
    }

    public byte[] textToVoiceNewTranxHttp(MicrosoftTTSRequest request) {
        String url = "http://117.50.159.249:7200/api/v1";
        JSONObject json = new JSONObject();
        json.put("text", request.getText());
        json.put("lang_type", request.getLanguageCode());
        json.put("format", "mp3");
        json.put("voice", request.getVoiceName());
        log.info("新译TTS请求:{}",json);
        HttpResponse response = HttpRequest.post(url).header("Content-Type", "application/json").body(json.toString()).execute();
        if (response.getStatus() == 200) {
            JSONObject result = JSONObject.parseObject(response.body());
            String status = result.getString("status");
            if ("00000".equals(status)) {
                String base64Data = result.getString("data");
                return Base64.getDecoder().decode(base64Data);
            }
        }
        log.error("新译TTS请求失败, {}", response);
        return null;
    }

    /**
     * 语言检测，返回语言id
     */
    public Integer textToDetectionInLanguages(Integer from, String fromCode, Integer to, String toCode, String text) {
        JSONArray documents = textToDetectionJson(Collections.singletonList(text), from, to);
        if (CollUtil.isEmpty(documents)) {
            return -1;
        }
        return documents.getJSONObject(0).getInteger("id");
    }

    /**
     * 语言检测
     **/
    public JSONArray textToDetectionJson(List<String> textList, Integer... expectedLangIds) {
        long start = System.currentTimeMillis();
        try {
            JSONArray documentArray = new JSONArray();
            for (int i = 0; i < textList.size(); i++) {
                JSONObject document = new JSONObject();
                document.put("id", i + 1);
                document.put("text", textList.get(i));
                documentArray.add(document);
            }
            JSONObject parameters = new JSONObject();
            parameters.put("modelVersion", "latest");
            JSONObject documentInput = new JSONObject();
            documentInput.put("documents", documentArray);
            JSONObject body = new JSONObject();
            body.put("kind", "LanguageDetection");
            body.put("parameters", parameters);
            body.put("analysisInput", documentInput);
            String responseBody = OkUtil.instance(MicrosoftProperty.ldHost).body(body.toJSONString().getBytes())
                    .method(HttpMethod.POST).contentType("application/json;charset=utf-8")
                    .header("Ocp-Apim-Subscription-Key", MicrosoftProperty.LdSecretKey).execute();

            log.debug("语言检测微软响应, textList: {}, responseBody:{}", textList, responseBody);
            JSONObject result = JSON.parseObject(responseBody);

            JSONArray documents = (JSONArray) JSONPath.eval(result, "$.results.documents");
            if (CollUtil.isNotEmpty(documents)) {
                List<JSONObject> languages = (List<JSONObject>) JSONPath.eval(documents, "$.detectedLanguage");
                JSONObject detectedLanguage = languages.stream().max(Comparator.comparingDouble(o -> o.getDouble("confidenceScore"))).orElse(null);
                if (detectedLanguage == null) {
                    return null;
                }
                Integer languageId = getLanguageId(detectedLanguage.getString("iso6391Name"), expectedLangIds);
                documents.getJSONObject(0).put("id", String.valueOf(languageId));
                documents.getJSONObject(0).remove("warnings");
            }
            return documents;
        } finally {
            log.info("==> 【微软LD语言检测】耗时：{} ms, 字数: {}", System.currentTimeMillis() - start,
                    textList.stream().map(String::length).reduce(0, Integer::sum));
        }
    }

    private static Integer getLanguageId(String languageCode, Integer... expectedLangIds) {
        if (StrUtil.isBlank(languageCode)) return ArrayUtil.get(expectedLangIds, 0);
        if ("(Unknown)".equals(languageCode)) return ArrayUtil.get(expectedLangIds, 0);
        if ("zh_cht".equals(languageCode)) { // expectedLangIds包含繁体，优先返回繁体的id
            if (ArrayUtil.contains(expectedLangIds, 118)) return 118; // 台湾繁体
            if (ArrayUtil.contains(expectedLangIds, 119)) return 119; // 粤语繁体
            return 128; // 中文繁体
        }
        if ("zh_chs".equals(languageCode)) return 122;
        Collection<Integer> langIds = LANGUAGE_CODE_MAP.get(languageCode.toLowerCase());
        if (CollUtil.isEmpty(langIds)) {
            Locale locale = Locale.forLanguageTag(languageCode);
            langIds = LANGUAGE_CODE_MAP.get(locale.getLanguage());
        }
        Integer detectedLangId;
        if (ArrayUtil.isNotEmpty(expectedLangIds)) {
            detectedLangId = Arrays.stream(expectedLangIds).filter(langIds::contains).findFirst()
                    .orElse(CollUtil.getFirst(langIds));
        } else {
            detectedLangId = CollUtil.getFirst(langIds);
        }
        return ObjectUtil.defaultIfNull(detectedLangId, ArrayUtil.get(expectedLangIds, 0));
    }

    /**
     * @Author ethon
     * @Description 文本翻译成音频
     * @Date 2023/10/9  4:35 PM
     **/
    @SneakyThrows
    public byte[] textToVoice(SpeechConfig speechConfig, MicrosoftTTSRequest request) {
        speechConfig.setSpeechSynthesisVoiceName(request.getVoiceName());
        speechConfig.setSpeechSynthesisOutputFormat(SpeechSynthesisOutputFormat.Audio16Khz128KBitRateMonoMp3);
        SpeechSynthesizer speechSynthesizer = new SpeechSynthesizer(speechConfig);
        SpeechSynthesisResult result = speechSynthesizer.SpeakText(request.getText());
        return result.getAudioData();
    }

    /**
     * @Author ethon
     * @Description 文本翻译成音频(代理)
     * @Date 2023/10/9  4:35 PM
     **/
    public byte[] textToVoiceProxy(String secretKey, MicrosoftTTSRequest request) {
        try {
            String url = "http://47.240.166.150:5666/microsoft/tts";
            log.info("文本翻译成音频(代理):{},{}", secretKey, request);
            JSONObject jo = new JSONObject();
            jo.put("text", request.getText());
            jo.put("languageCode", request.getVoiceName());
            jo.put("gender", request.getGender());
            jo.put("ttsSecurityKey", secretKey);
            byte[] bytes = OkUtil.instance(url).body(jo.toJSONString().getBytes()).method(HttpMethod.POST).contentType("application/json;charset=utf-8").executeBytes();
            return bytes;
        } catch(Exception e) {
            log.error("文本翻译成音频(代理)异常:{}", request, e);
            return null;
        }
    }

    public static void main(String[] args) {
//        MicrosoftTTSRequest ttsRequest = MicrosoftTTSRequest.builder().text("hello").languageCode("en-US").gender("0").voiceName("en-US-JennyMultilingualNeural").build();
        MicrosoftServer server = new MicrosoftServer();
//        byte[] bytes = server.textToVoiceProxy(MicrosoftProperty.secretKey, ttsRequest);
//        System.out.println(bytes.length);

//        Integer langId = server.textToDetectionInLanguages(119, "yue", 122, "zh-CN", "我想知點樣去香港的中環，搭咩交通工具比較方便？");
//        System.err.println("langId = " + langId);

//        JSONArray langId = server.textToDetectionJson(Arrays.asList("how are you 你好"));
//        System.err.println("langId = " + langId);
//        MicrosoftTTSRequest request = MicrosoftTTSRequest.builder()
//                .gender("2").voiceName("zh-CN-XiaoxiaoNeural").languageCode("zh-CN")
//                .text("你好，很高兴见到你").languageCode("zh-CN").build();
//        byte[] bytes = server.ttsNew(request);
//        FileUtil.writeBytes(bytes, "/Users/mike/Downloads/test.mp3");
    }
}

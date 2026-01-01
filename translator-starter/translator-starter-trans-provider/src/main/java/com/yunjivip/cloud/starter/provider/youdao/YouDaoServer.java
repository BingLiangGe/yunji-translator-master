package com.yunjivip.cloud.starter.provider.youdao;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.annotation.TransMonitorLog;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.youdao.enums.YoudaoEnum;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoASRRequest;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoTTRequest;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoTTSRequest;
import com.yunjivip.cloud.starter.provider.youdao.utils.MD5Util;
import com.yunjivip.cloud.starter.provider.youdao.utils.SHA256Util;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class YouDaoServer {
    /**
     * 文本翻译成文本
     *
     * @param request
     * @return
     */
    public String textToText(YouDaoTTRequest request) {
        String url = String.format("%s%s", request.getHost(), YoudaoEnum.translate.getType());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String salt = String.valueOf(System.currentTimeMillis());
        String src = request.getAppKey() + truncate(request.getText()) + salt + curtime + request.getSubscriptionKey(); // 加密前的原文
        String sign = SHA256Util.getDigestSHA256(src);
        String execute = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("from", request.getSourcesLanguageCode())
                .params("to", request.getTargetLanguageCode())
                .params("signType", "v3")
                .params("curtime", curtime)
                .params("appKey", request.getAppKey())
                .params("q", request.getText())
                .params("salt", salt)
                .params("sign", sign)
                .execute();
        JSONObject jsonObject = JSONObject.parseObject(execute);
        JSONArray translation = jsonObject.getJSONArray("translation");
        if(translation==null || translation.isEmpty()){
            return null;
        }
        StringBuffer sb=new StringBuffer();
        for (int i = 0; i < translation.size(); i++) {
            sb.append(translation.getString(i));
        }
        return sb.toString();
    }

    /**
     * 文本翻译成音频
     *
     * @param request
     * @return
     */
    public byte[] textToVoice(YouDaoTTSRequest request) {
        try {
            String text = request.getText();
            // 随机数
            String salt = String.valueOf(System.currentTimeMillis());
            String sign = MD5Util.md5(request.getAppKey() + text + salt + request.getSubscriptionKey());
            Response response = OkUtil.instance(String.format("%s%s", request.getHost(), YoudaoEnum.tts.getType()))
                .method(HttpMethod.POST)
                .params("q", text)
                .params("langType", request.getLanguageCode())
                .params("appKey", request.getAppKey())
                .params("salt", salt)
                .params("sign", sign.toUpperCase())
                .params("format", "mp3")
                .params("voice", request.getGender().toString())
                .executeResponse();
            if (null == response) return null;
            String header = response.headers().get("Content-Type");
            if ("audio/mp3".equals(header)) return response.body().bytes();
            //如果响应是wav
            if ("audio/x-wav".equals(header)) return response.body().bytes();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 音频翻译成文本(Http)
     *
     * @param request
     * @return
     */
    public String voiceToText(YouDaoASRRequest request) {
        String url = String.format("%s%s", request.getHost(), YoudaoEnum.asr.getType());
        String curtime = String.valueOf(System.currentTimeMillis() / 1000);
        String salt = UUID.randomUUID().toString();
        String src = request.getAppKey() + truncate(request.getVoice()) + salt + curtime + request.getSubscriptionKey();
        String sign = SHA256Util.getDigestSHA256(src);
        String execute = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("q", request.getVoice())
                .params("langType", request.getLanguageCode())
                .params("appKey", request.getAppKey())
                .params("salt", salt)
                .params("curtime", curtime)
                .params("sign", sign)
                .params("signType", "v2")
                .params("format", "wav")
                .params("rate", "16000")
                .params("channel", "1")
                .params("type", "1")
                .execute();
        JSONObject resultJSON = JSONObject.parseObject(execute);
        JSONArray result = resultJSON.getJSONArray("result");
        if(EmptyUtils.isEmpty(result)){
            return null;
        }
        StringBuffer sb=new StringBuffer();
        for (int i = 0; i < result.size(); i++) {
            sb.append(result.getString(i));
        }
        return sb.toString();
    }


    private static String truncate(String q) {
        if (q == null) {
            return null;
        }
        int len = q.length();
        return len <= 20 ? q : (q.substring(0, 10) + len + q.substring(len - 10, len));
    }

    public static void main(String[] args) {

        YouDaoTTRequest request = YouDaoTTRequest.builder()
        String result = new YouDaoServer().textToText(request);
        System.out.println(result);
    }
}

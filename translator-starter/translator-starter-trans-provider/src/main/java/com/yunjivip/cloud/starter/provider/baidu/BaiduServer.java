package com.yunjivip.cloud.starter.provider.baidu;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.AudioRateEnum;
import com.yunjivip.cloud.core.utils.MD5Utils;
import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.baidu.enums.AsrFileType;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTRequest;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTSRequest;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiduAsrRequest;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;

import java.util.Base64;
import java.util.UUID;

@Component
public class BaiduServer {

    /**
     * 百度TTS获取token
     *
     * @param host      认证地址
     * @param apiKey    应用key
     * @param secretKey 应用秘钥
     * @return
     */
    public String token(String host, String apiKey, String secretKey) {
        String execute = OkUtil.instance(host)
                .method(HttpMethod.POST)
                .params("grant_type", "client_credentials")
                .params("client_id", apiKey)
                .params("client_secret", secretKey)
                .execute();
        JSONObject jsonObject = JSONObject.parseObject(execute);
        return jsonObject.getString("access_token");
    }

    /**
     * 文本翻译成文本
     *
     * @param request
     * @return
     */
    public String textToText(BaiDuTTRequest request) {
        String url = request.getHost() + "/api/trans/vip/translate";
        // 随机数
        String salt = String.valueOf(System.currentTimeMillis());
        // 签名
        String src = request.getAppId() + request.getText() + salt + request.getSecurityKey(); // 加密前的原文
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .params("q", request.getText())
                .params("from", request.getSourcesLanguageCode())
                .params("to", request.getTargetLanguageCode())
                .params("appid", request.getAppId())
                .params("salt", salt)
                .params("sign", MD5Utils.MD5Encode(src))
                .execute();
    }

    /**
     * 文本翻译成语音
     *
     * @param request
     * @return
     */
    public byte[] textToVoice(BaiDuTTSRequest request) {
        return OkUtil.instance(request.getHost())
                .method(HttpMethod.POST)
                .params("lan", request.getLanguageCode())
                .params("ctp", 1)//客户端类型，web端固定为1
                .params("cuid", UUID.randomUUID().toString())
                .params("tok", request.getToken())
                .params("tex", request.getText())
                .params("per", request.getPer())
                .params("aue", 6)//描述请看传入的实体类
                .executeBytes();
    }

    /**
     * 百度 asr拾音，pcm上传，16000的采样率
     *
     * @param cuid         请求唯一标志
     * @param token        百度开发者后台调用，生成的access_token
     * @param languageCode 语言识别模型id，默认1537（普通话 输入法模型），dev_pid参数见本节开头的表格 等同于语言码
     * @param body         pcm文件内容
     * @return 识别结果的字符串
     */
    public String voiceToText(String host, String token, String cuid, String languageCode, AsrFileType fileType, byte[] body) {
        String url = String.format("%s?cuid=%s&token=%s&dev_pid=%s", host, cuid, token, languageCode);
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .body(body)
                .contentType(String.format("%s;rate=%s", fileType.getFormat(), AudioRateEnum.RATE_16000.getRate()))
                .execute();
    }

    public String voiceToText2(String host, String token, String cuid, String languageCode, AsrFileType fileType, byte[] body) {
        BaiduAsrRequest b = new BaiduAsrRequest();
        b.setFormat("pcm");
        b.setRate(16000);
        b.setChannel(1);
        b.setCuid(cuid);
        b.setToken(token);
        b.setDevPid(languageCode);
        b.setSpeech(Base64Utils.encodeToString(body));
        b.setLen(body.length);
        return OkUtil.instance(host)
                .method(HttpMethod.POST)
                .jsonPost(JSONObject.toJSON(b))
                .contentType("application/json")
                .execute();
    }


    @SneakyThrows
    public static void testTextToVoice(String apiKey, String secretKey) {
        BaiduServer baiduServer = new BaiduServer();
        //度小宇=1，度小美=0，度逍遥=3，度丫丫=4} | 精品音库: {度博文=106，度小童=110，度小萌=111，度米朵=103，度小娇=5
        String token = baiduServer.token("https://openapi.baidu.com/oauth/2.0/token", apiKey,secretKey);
        BaiDuTTSRequest zh = BaiDuTTSRequest.builder()
                .host("https://tsn.baidu.com/text2audio")
                .languageCode("zh")
                .text("小学的钟声响起了。小明没有妈妈。")
                .token(token)
                .per(0)
                .build();
        byte[] bytes = baiduServer.textToVoice(zh);
        FileUtil.bytes2File(PcmWavUtil.parse(bytes, 16000), "/Users/mac/Downloads/test/123.wav");
    }

    @SneakyThrows
    private void testVoiceToText() {
        byte[] bytes = FileUtil.file2byte("D:/test/testOgg.ogg");
        String url = "http://vop.baidu.com/server_api";
        String token = token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy");
        BaiduAsrRequest request = new BaiduAsrRequest();
        request.setChannel(1);
        request.setCuid(String.format("baidu-asr-%s", System.currentTimeMillis()));
        request.setFormat("pcm");
        request.setRate(16000);
        request.setToken(token);
        request.setSpeech(Base64.getEncoder().encodeToString(bytes));
        request.setLen(bytes.length);
        OkUtil.instance(url)
                .method(HttpMethod.POST)
                .jsonPost(JSONObject.toJSON(request))
                .contentType("application/json")
                .execute();
    }

    private void testTextToText() {
        BaiDuTTRequest request = BaiDuTTRequest.builder()
                .appId("20161125000032711")
                .securityKey("6sRkYWCUcZ9zckzhzaeu")
                .sourcesLanguageCode("zh")
                .targetLanguageCode("en")
                .text("我是中国人")
                .host("http://api.fanyi.baidu.com")
                .build();
        String result = textToText(request);
        System.err.println(result);
    }

    private void testToken() {
        System.err.println(token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy"));
    }


    @SneakyThrows
    public static void main(String[] args) {
        //testTextToText();
        //testToken();
        //testTextToVoice("YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy");
        testTextToVoice("7pVKk0fM1lTTwoTJW0bbp4wY", "8URrV0KeSJcxyvzyyvokwWx9CBES2uhu");

//        BaiduServer baiduServer = new BaiduServer();
//        baiduServer.testVoiceToText();
//        System.out.println(voiceToText("http://vop.baidu.com/server_api"
//                , token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy")
//                , String.format("baidu-asr-%s", SnowFlake.nextId())
//                , "1537"
//                , AsrFileType.WAV
//                , FileUtil.file2byte("/Users/x-tan/Desktop/你好.wav")));
    }

}

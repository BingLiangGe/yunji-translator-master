package com.yunjivip.cloud.ws.gateway.outreach.tts;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.tts.base.TtsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

/**
 * 谷歌Tts服务实现类
 *
 * @author: caish
 * @date: 2021-07-12
 */
@Slf4j
@Component
public class GoogleTtsServiceImpl implements TtsService {

    @Autowired
    private MessageConsumer messageConsumer;

    @Override
    public void textToVoice(WsApiCodeEnum action, String sid, String text, TtsChannelSelectorVO vo, Integer sound) {
        log.info("谷歌TTS服务,[TTS],action:{},sid:{},语言code:{},方言code:{},text:{}", action, sid, vo.getTo().getLanguageCode(), vo.getTo().getDialectCode(), text);
        long time = System.currentTimeMillis();
        JSONObject jo = new JSONObject();
        jo.put("data", text);
        jo.put("sourcesLanguageCode", vo.getTo().getLanguageCode());
        byte[] bytes = null;
        try {
            //bytes = GoogleServer.textToVoice(text,vo.getTo().getLanguageCode(), SsmlVoiceGender.FEMALE);
            bytes = OkUtil.instance("http://47.240.166.150:5666/google/tts").body(jo.toJSONString().getBytes()).method(HttpMethod.POST).contentType("application/json;charset=utf-8").executeBytes();
            log.info("谷歌TTS服务,[TTS]谷歌请求结束,香港服务器请求结束,返回结果:{},{},{}", sid, text, bytes.length);
        } catch(Exception e) {
            log.error("谷歌TTS服务异常,[TTS],action:{},sid:{},异常:{}", action, sid, e);
        }
        if (bytes == null || bytes.length <= 0) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.GOOGLE.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
            return;
        }
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        InputStream inputStream = new ByteArrayInputStream(bytes);
        OSSClient ossClient = OSSClient.builder(OSSBucketEnum.YJ_SPEECH);
        ossClient.put(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE, uuid.concat(".mp3"), inputStream, bytes.length, ".mp3");
        String url = ossClient.url(OSSUrlGetRequestParams.builder().key(uuid.concat(".mp3")).folder(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE).shutDown(true).build());
        if (StringUtils.isBlank(url)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.GOOGLE.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.GOOGLE.name(), time, url));
        }
    }

    @Override
    public void releaseConn(String sid) {
    }
}

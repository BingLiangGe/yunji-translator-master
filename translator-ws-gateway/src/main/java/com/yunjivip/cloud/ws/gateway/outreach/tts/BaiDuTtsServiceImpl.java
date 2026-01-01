package com.yunjivip.cloud.ws.gateway.outreach.tts;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTSRequest;
import com.yunjivip.cloud.ws.gateway.config.BaiDuProperty;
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
 * 百度Tts服务实现类
 *
 * @author: caish
 * @date: 2021-07-12
 */
@Slf4j
@Component
public class BaiDuTtsServiceImpl implements TtsService {

    @Autowired
    private BaiDuProperty baiDuProperty;
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private BaiduServer baiduServer;

    @Override
    public void textToVoice(WsApiCodeEnum action, String sid, String text, TtsChannelSelectorVO vo, Integer sound) {
        log.info("百度TTS服务,[TTS],action:{},sid:{},语言code:{},方言code:{},text:{}", action, sid, vo.getTo().getLanguageCode(), vo.getTo().getDialectCode(), text);
        long time = System.currentTimeMillis();
        String token = baiduServer.token(baiDuProperty.getAuthHost(), baiDuProperty.getTtsApiKey(), baiDuProperty.getTtsSecretKey());
        Integer per = (sound == 2 ? 1 : 0);
        BaiDuTTSRequest zh = BaiDuTTSRequest.builder().host(baiDuProperty.getTtsHost()).languageCode(vo.getTo().getLanguageCode()).text(text).token(token).per(per).build();
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        byte[] bytes = null;
        try {
            bytes = baiduServer.textToVoice(zh);
            log.info("百度TTS服务,[TTS]百度请求结束,返回结果:{},{},{}", sid, text, bytes.length);
        } catch(Exception e) {
            log.error("百度TTS服务异常,[TTS],action:{},sid:{},异常:{}", action, sid, e);
        }
        if (bytes == null || bytes.length <= 0) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.BAIDU.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
            return;
        }
        InputStream inputStream = new ByteArrayInputStream(bytes);
        OSSClient ossClient = OSSClient.builder(OSSBucketEnum.YJ_SPEECH);
        ossClient.put(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE, uuid, inputStream, bytes.length, ".mp3");
        String url = ossClient.url(OSSUrlGetRequestParams.builder().key(uuid).folder(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE).shutDown(true).build());
        if (StringUtils.isBlank(url)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.BAIDU.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.BAIDU.name(), time, url));
        }
    }

    @Override
    public void releaseConn(String sid) {

    }


    public static void main(String[] args) {
        BaiduServer.testTextToVoice("I5CpK9Ul5zupEzo3tsaHs46i", "PIDa66qAuqzsL5WgMQ7Lx67iDop2N2i4");
    }
}

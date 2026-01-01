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
import com.yunjivip.cloud.starter.provider.youdao.YouDaoServer;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoTTSRequest;
import com.yunjivip.cloud.ws.gateway.config.YouDaoProperty;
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
 * 有道Tts服务实现类
 *
 * @author: caish
 * @date: 2021-07-12
 */
@Slf4j
@Component
public class YouDaoTtsServiceImpl implements TtsService {
    @Autowired
    private YouDaoProperty youDaoProperty;
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private YouDaoServer youDaoServer;

    @Override
    public void textToVoice(WsApiCodeEnum action, String sid, String text, TtsChannelSelectorVO vo, Integer sound) {
        log.info("有道 -> [TTS] -> action:{}, sid:{}, languageCode:{}, dialectCode:{}, text:{}", action, sid, vo.getTo().getLanguageCode(), vo.getTo().getDialectCode(), text);
        long time = System.currentTimeMillis();
        YouDaoTTSRequest youDaoTTSRequest = YouDaoTTSRequest.builder().appKey(youDaoProperty.getAppKey()).subscriptionKey(youDaoProperty.getSecretKey()).text(text).languageCode(vo.getTo().getLanguageCode()).host(youDaoProperty.getHost()).gender(vo.getTo().getGender()).build();
        byte[] bytes = null;
        try {
            bytes = youDaoServer.textToVoice(youDaoTTSRequest);
            log.info("[TTS] -> 有道请求结束, 返回结果:{},{},{}", sid, text, bytes.length);
        } catch(Exception e) {
            log.error("有道 -> [TTS] -> action:{}, sid:{}, 异常:{}", action, sid, e);
        }

        if (bytes == null || bytes.length <= 0) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.YOUDAO.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
        }
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        InputStream inputStream = new ByteArrayInputStream(bytes);
        OSSClient ossClient = OSSClient.builder(OSSBucketEnum.YJ_SPEECH);
        ossClient.put(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE, uuid, inputStream, bytes.length, ".mp3");
        String url = ossClient.url(OSSUrlGetRequestParams.builder().key(uuid).folder(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE).shutDown(true).build());
        if (StringUtils.isBlank(url)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.YOUDAO.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.YOUDAO.name(), time, url));
        }
    }

    @Override
    public void releaseConn(String sid) {

    }
}

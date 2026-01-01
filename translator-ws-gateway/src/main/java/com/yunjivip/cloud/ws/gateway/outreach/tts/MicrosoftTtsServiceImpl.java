package com.yunjivip.cloud.ws.gateway.outreach.tts;

import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.core.constants.DeviceConfigs;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.service.auth.MicrosoftAuthService;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTSRequest;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.tts.base.TtsService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 微软Tts服务实现类
 *
 * @author: caish
 * @date: 2021-07-12
 */
@Slf4j
@Component
public class MicrosoftTtsServiceImpl implements TtsService {

    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private MicrosoftServer microsoftServer;
    @DubboReference
    private MicrosoftAuthService microsoftAuthService;
    @Autowired
    private OSSClient ossClient;
    @Autowired
    private SessionCache sessionCache;

    private final LoadingCache<String, Integer> sidCache = CacheBuilder.newBuilder().maximumSize(Integer.MAX_VALUE).expireAfterWrite(5, TimeUnit.MINUTES).build(new CacheLoader<String, Integer>() {
        @Override
        public Integer load(String key) {
            return 0;
        }
    });


    /**
     * @Author ethon
     * @Description 微软TTS服务
     * 声音：0:系统默认 1:女声音 2:男声  默认是2
     * @Date 2023/10/9  4:58 PM
     **/
    @SneakyThrows
    @Override
    public void textToVoice(WsApiCodeEnum action, String sid, String text, TtsChannelSelectorVO vo, Integer sound) {
        String languageCode = vo.getTo().getLanguageCode();
        log.info("微软TTS服务,[TTS],action:{},sid:{},语言code:{},方言code:{},sound:{},text:{}", action, sid, languageCode, vo.getTo().getDialectCode(), sound, text);
        if (StringUtils.isEmpty(text)) {
            log.error("微软TTS服务,文本空了,[TTS],action:{},sid:{},语言code:{},方言code:{},sound:{},text:{}", action, sid, languageCode, vo.getTo().getDialectCode(), sound, text);
            return;
        }
//        Integer size = sidCache.get(sid);
//        if (size > 3) {
//            log.error("微软TTS服务,重复了,[TTS],action:{},sid:{},语言code:{},方言code:{},sound:{},text:{}", action, sid, languageCode, vo.getTo().getDialectCode(), sound, text);
//            return;
//        } else {
//            sidCache.put(sid, size + 1);
//        }
        long time = System.currentTimeMillis();
        byte[] bytes = null;
        try {
            //默认女声
            String voiceName = vo.getTo().getVoiceName();
            String speakerProfileId = null;
            if (2 == sound) {
                voiceName = vo.getTo().getVoiceNameMan();
            } else if (3 == sound) {
                // 获取设备的声音配置ID
                JSONObject deviceConfig = sessionCache.getDeviceConfig(sid);
                speakerProfileId = deviceConfig.getString(DeviceConfigs.microsoft_tts_speakerProfileId);
            }
            MicrosoftTTSRequest ttsRequest = MicrosoftTTSRequest.builder().text(text).languageCode(languageCode)
                    .speakerProfileId(speakerProfileId)
                    .gender(sound + "").voiceName(voiceName).build();
//            if ("zh-CN".equalsIgnoreCase(languageCode)) {
//                ttsRequest.setVoiceName(2 == sound ? "Siruo" : "Zhengyu");
//                bytes = microsoftServer.textToVoiceNewTranxHttp(ttsRequest);
//            } else if ("en-US".equalsIgnoreCase(languageCode)) {
//                ttsRequest.setVoiceName(2 == sound ? "James" : "Sophie");
//                bytes = microsoftServer.textToVoiceNewTranxHttp(ttsRequest);
//            } else {
//                bytes = microsoftServer.textToVoice(microsoftAuthService.getToken(), ttsRequest);
                bytes = microsoftServer.ttsNew(sid, ttsRequest);
//            }
            //bytes = microsoftServer.textToVoiceProxy(MicrosoftProperty.secretKey, ttsRequest);
            log.info("微软TTS服务,[TTS]微软请求结束,返回结果,sid:{},text:{},bytes:{}", sid, text,
                    Optional.ofNullable(bytes).map(b -> b.length).orElse(null));
        } catch(Exception e) {
            log.error("微软TTS服务异常,[TTS],action:{},sid:{},异常:{}", action, sid, e);
        }
        if (bytes == null || bytes.length == 0) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.TTS_NOT_FOUND.reasonZh()));
            return;
        }

        InputStream inputStream = new ByteArrayInputStream(bytes);
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        ossClient.put(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE, uuid.concat(".mp3"), inputStream, bytes.length, ".mp3");
        String url = ossClient.url(OSSUrlGetRequestParams.builder().key(uuid.concat(".mp3")).folder(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE).build());
        log.info("微软TTS服务。[{}]返回结果：sid: {}, bytes: {}, url: {}", action, sid, bytes.length, url);
        if (StringUtils.isBlank(url)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.TTS_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.MICROSOFT.name(), time, url));
        }
    }

    /**
     * @Author ethon
     * @Description 则释放远程等待的连接
     * @Date 2023/10/9  5:27 PM
     **/
    @Override
    public void releaseConn(String sid) {
    }
}

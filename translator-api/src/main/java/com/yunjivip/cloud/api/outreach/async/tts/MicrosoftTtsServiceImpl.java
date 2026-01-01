package com.yunjivip.cloud.api.outreach.async.tts;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.model.TtsChannelSelectorVO;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.constants.DeviceConfigs;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTSRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

/**
 * 微软文字转语音服务实现类
 * <p>
 * Created by mike on 2025/04/19
 *
 * @see TtsService
 */
@Slf4j
@Component
public class MicrosoftTtsServiceImpl implements TtsService {
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private MicrosoftServer microsoftServer;
    @Autowired
    private OSSClient ossClient;
    @DubboReference
    private DeviceDubboService deviceDubboService;

    @Override
    public String textToSpeech(WsApiCodeEnum action, String sid, String text, Integer sound, TtsChannelSelectorVO vo, ApiAuthEntity auth) throws Exception {
        String languageCode = vo.getTo().getLanguageCode();
        log.info("微软TTS服务,[TTS],action:{},sid:{},语言code:{},方言code:{},sound:{},text:{}", action, sid, languageCode, vo.getTo().getDialectCode(), sound, text);
        long time = System.currentTimeMillis();
        String voiceName = vo.getTo().getVoiceName();
        String speakerProfileId = null;
        if (2 == sound) {
            voiceName = vo.getTo().getVoiceNameMan();
        } else if (3 == sound) {
            // 获取设备的声音配置ID
            speakerProfileId = getSpeakerProfileId(auth);
        }
        byte[] bytes = microsoftServer.ttsNew(sid, MicrosoftTTSRequest.builder().text(text)
                .languageCode(languageCode).gender(sound + "").voiceName(voiceName)
                .speakerProfileId(speakerProfileId)
                .concurrency(false).build());
        if (ArrayUtil.isNotEmpty(bytes)) {
            InputStream inputStream = new ByteArrayInputStream(bytes);
            String uuid = UUID.randomUUID().toString().replaceAll("-", "");
            ossClient.put(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE, uuid.concat(".mp3"), inputStream, bytes.length, ".mp3");
            String url = ossClient.url(OSSUrlGetRequestParams.builder().key(uuid.concat(".mp3")).folder(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE).build());
            if (StrUtil.isNotBlank(url)) {
                return url;
            }
        }
        return null;
    }

    private String getSpeakerProfileId(ApiAuthEntity auth) {
        Object speakerProfileId = deviceDubboService.getDeviceConfig(auth.getTag(), DeviceConfigs.microsoft_tts_speakerProfileId);
        return Convert.toStr(speakerProfileId);
    }
}

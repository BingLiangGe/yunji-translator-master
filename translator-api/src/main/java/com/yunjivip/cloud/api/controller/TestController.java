package com.yunjivip.cloud.api.controller;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.constants.DeviceConfigs;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftTts;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 自己测试用
 * <p>
 * Created by mike on 2025/05/27
 */
@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @DubboReference
    private DeviceDubboService deviceDubboService;

    @PostMapping("/tts")
    public ResponseEntity<Resource> tts(@RequestBody JSONObject request) {
        String deviceTag = request.getString("tag");
        Integer langId = request.getInteger("langId");
        String content = request.getString("text");
        int gender = request.getIntValue("gender");
        TransLangSupportVO langSupport = getLangSupport(langId);
        if (langSupport == null) {
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        String voice = gender == 0 || gender == 1 ? langSupport.getVoiceName() : langSupport.getVoiceNameMan();

        JSONObject deviceConfig = deviceDubboService.getDeviceConfig(deviceTag);
        String speakerProfileId = deviceConfig.getString(DeviceConfigs.microsoft_tts_speakerProfileId);
        byte[] synthesis = MicrosoftTts.getInstance(speakerProfileId != null)
                .synthesis(SnowFlake.nextStrId(), content, speakerProfileId, voice, langSupport.getLanguageCode());
        return ResponseEntity.ok()
                .contentLength(synthesis.length)
                .contentType(MediaType.parseMediaType("audio/mp3"))
                .body(new ByteArrayResource(synthesis));
    }

    /**
     * 获取语言支持
     */
    private TransLangSupportVO getLangSupport(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TTS, TranslatorNameEnum.MICROSOFT), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }
}

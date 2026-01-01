package com.yunjivip.cloud.core.constants;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.util.TypeUtils;

import java.util.Map;

/**
 * 设备配置定义
 * <p>
 * Created by mike on 2025/04/23
 */
public class DeviceConfigs {

    // 微软ASR识别 语句分段静音超时时间
    public static final String microsoft_asr_segmentationSilenceTimeoutMs = "microsoft.asr.segmentationSilenceTimeoutMs";
    // 微软ASR识别 删除不流畅之处
    public static final String microsoft_asr_disfluencyRemoval = "microsoft.asr.disfluencyRemoval";
    // 微软TTS 声音克隆个人声音配置ID
    public static final String microsoft_tts_speakerProfileId = "microsoft.tts.speakerProfileId";

    public static <T> T get(Map<String, ?> deviceConfig, String key, Class<T> castClass) {
        return get(deviceConfig, key, castClass, null);
    }

    public static <T> T get(Map<String, ?> deviceConfig, String key, Class<T> castClass, T defaultValue) {
        T castValue = TypeUtils.castToJavaBean(deviceConfig.get(key), castClass);
        return ObjectUtil.defaultIfNull(castValue, defaultValue);
    }
}

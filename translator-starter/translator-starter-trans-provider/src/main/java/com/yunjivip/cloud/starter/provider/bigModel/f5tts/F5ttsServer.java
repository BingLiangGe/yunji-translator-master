package com.yunjivip.cloud.starter.provider.bigModel.f5tts;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * F5-TTS 语音克隆服务
 * <p>
 * Created by mike on 2025/05/26
 */
@Slf4j
@Component
public class F5ttsServer {

    @Autowired
    private F5ttsConfig f5ttsConfig;

    /**
     * 声音克隆
     *
     * @param refAudioUrl 源声音地址
     * @param refText     源声音文本
     * @param genText     需要克隆生成tts文本
     */
    public byte[] voiceClone(String refAudioUrl, String refText, String genText) {
        String extName = FileNameUtil.extName(refAudioUrl);
        JSONObject params = new JSONObject();
        if ("pcm".equalsIgnoreCase(extName)) {
            params.put("sample_width", 2);
            params.put("frame_rate", 16000);
            params.put("channels", 1);
        }
        params.put("ref_audio", refAudioUrl);
        params.put("ref_text", refText);
        params.put("gen_text", genText);

        log.info("请求f5-tts合成克隆声音参数: {}", params);
        try (HttpResponse response = HttpUtil.createPost(f5ttsConfig.getUrl())
                .form(params)
                .timeout(10 * 1000)
                .execute()) {
            if (response.isOk()) {
                byte[] bytes = response.bodyBytes();
                log.info("F5-TTS克隆成功, refText: {}, genText: {}, bytesLength: {}", refText, genText, bytes.length);
                return bytes;
            }
            throw new BusinessException(ResponseStatus.VOICE_CLONE_FAIL, response.body());
        } catch (Exception e) {
            log.error("f5-tts合成克隆tts异常", e);
            throw new BusinessException(ResponseStatus.VOICE_CLONE_FAIL, e.getMessage());
        }
    }
}

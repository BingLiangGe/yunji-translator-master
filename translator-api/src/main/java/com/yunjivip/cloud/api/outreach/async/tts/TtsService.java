package com.yunjivip.cloud.api.outreach.async.tts;

import com.yunjivip.cloud.api.outreach.model.TtsChannelSelectorVO;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;

/**
 * TtsService tts服务
 * <p>
 * Created by mike on 2025/04/19
 */
public interface TtsService {

    /**
     * 文本到语音
     */
    String textToSpeech(WsApiCodeEnum action, String sid, String text, Integer sound, TtsChannelSelectorVO vo, ApiAuthEntity auth) throws Exception;
}
